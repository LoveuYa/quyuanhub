package com.quyuanhub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quyuanhub.entity.TbPost;
import com.quyuanhub.entity.TbReply;
import com.quyuanhub.entity.TbUser;
import com.quyuanhub.mapper.TbPostMapper;
import com.quyuanhub.mapper.TbReplyMapper;
import com.quyuanhub.mapper.TbUserMapper;
import com.quyuanhub.util.Result;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.io.File;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private TbUserMapper tbUserMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Value("${avatar.upload-path:D:/AAA/quyuanhub/uploads/avatars/}")
    private String uploadPath;
    
    @Value("${avatar.access-url:/uploads/avatars/}")
    private String accessUrl;

    @PostMapping("/login")
    @ResponseBody
    public Result<TbUser> login(@RequestBody Map<String, String> data, HttpSession session) {
        String username = data.get("username");
        String password = data.get("password");

        System.out.println("收到登录请求 - 用户名: " + username);

        LambdaQueryWrapper<TbUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbUser::getUsername, username);
        TbUser user = tbUserMapper.selectOne(wrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        // ✅ 检查用户状态
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }

        if (passwordEncoder.matches(password, user.getPassword())) {
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            return Result.success("登录成功", user);
        } else {
            return Result.error("用户名或密码错误");
        }
    }

    // 注册
    @PostMapping("/register")
    public Result<String> register(@RequestBody TbUser user) {
        // 检查用户名
        LambdaQueryWrapper<TbUser> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(TbUser::getUsername, user.getUsername());
        if (tbUserMapper.selectOne(wrapper1) != null) {
            return Result.error("用户名已存在");
        }
        
        // 检查邮箱
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            LambdaQueryWrapper<TbUser> wrapper2 = new LambdaQueryWrapper<>();
            wrapper2.eq(TbUser::getEmail, user.getEmail());
            if (tbUserMapper.selectOne(wrapper2) != null) {
                return Result.error("邮箱已被注册");
            }
        }
        
        // 检查手机号
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            LambdaQueryWrapper<TbUser> wrapper3 = new LambdaQueryWrapper<>();
            wrapper3.eq(TbUser::getPhone, user.getPhone());
            if (tbUserMapper.selectOne(wrapper3) != null) {
                return Result.error("手机号已被注册");
            }
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("user");
        user.setStatus(1);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        
        tbUserMapper.insert(user);
        return Result.success("注册成功");
    }

    // 获取当前用户
    @GetMapping("/currentUser")
    public Result<TbUser> getCurrentUser(HttpSession session) {
        TbUser user = (TbUser) session.getAttribute("user");
        if (user == null) {
            return Result.error("未登录");
        }
        TbUser freshUser = tbUserMapper.selectById(user.getId());
        return Result.success("获取成功", freshUser);
    }

    // 修改资料
    @PostMapping("/updateProfile")
    public Result<String> updateProfile(@RequestBody Map<String, Object> data, HttpSession session) {
        TbUser sessionUser = (TbUser) session.getAttribute("user");
        if (sessionUser == null) {
            return Result.error("请先登录");
        }
        
        Long userId = Long.valueOf(data.get("userId").toString());
        String nickname = (String) data.get("nickname");
        String email = (String) data.get("email");
        String phone = (String) data.get("phone");
        String signature = (String) data.get("signature");
        
        TbUser user = new TbUser();
        user.setId(userId);
        user.setNickname(nickname);
        user.setEmail(email);
        user.setPhone(phone);
        user.setSignature(signature);
        user.setUpdateTime(new Date());
        
        tbUserMapper.updateById(user);
        
        TbUser updatedUser = tbUserMapper.selectById(userId);
        session.setAttribute("user", updatedUser);
        
        return Result.success("资料修改成功");
    }

    // 修改密码
    @PostMapping("/changePassword")
    public Result<String> changePassword(@RequestBody Map<String, Object> data, HttpSession session) {
        TbUser sessionUser = (TbUser) session.getAttribute("user");
        if (sessionUser == null) {
            return Result.error("请先登录");
        }
        
        Long userId = Long.valueOf(data.get("userId").toString());
        String oldPassword = (String) data.get("oldPassword");
        String newPassword = (String) data.get("newPassword");
        
        TbUser user = tbUserMapper.selectById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("当前密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(new Date());
        tbUserMapper.updateById(user);
        
        session.invalidate();
        return Result.success("密码修改成功，请重新登录");
    }

    // 上传头像（简化版，不压缩）
    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(@RequestParam("avatar") MultipartFile file,
                                       @RequestParam("userId") Long userId,
                                       HttpSession session) {
        TbUser sessionUser = (TbUser) session.getAttribute("user");
        if (sessionUser == null || !sessionUser.getId().equals(userId)) {
            return Result.error("请先登录");
        }

        try {
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }

            // 验证文件大小（2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("图片大小不能超过2MB");
            }

            // 创建目录
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 获取文件扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 生成唯一文件名
            String filename = UUID.randomUUID().toString() + extension;
            File destFile = new File(uploadPath + filename);

            // 直接保存文件（不压缩）
            file.transferTo(destFile);

            // 删除旧头像
            TbUser user = tbUserMapper.selectById(userId);
            if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
                String oldFileName = user.getAvatar().substring(user.getAvatar().lastIndexOf("/") + 1);
                File oldFile = new File(uploadPath + oldFileName);
                if (oldFile.exists()) {
                    oldFile.delete();
                }
            }

            // 更新数据库
            String avatarUrl = accessUrl + filename;
            user.setAvatar(avatarUrl);
            user.setUpdateTime(new Date());
            tbUserMapper.updateById(user);

            // 更新 session
            session.setAttribute("user", user);

            return Result.success("头像上传成功", avatarUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    // 退出登录
    @PostMapping("/logout")
    public Result<String> logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出成功");
    }


    @Autowired
    private TbReplyMapper tbReplyMapper;
    @Autowired
    private TbPostMapper tbPostMapper;
    @PostMapping("/reply/create")
    @ResponseBody
    public Result<String> createReply(@RequestBody Map<String, Object> data, HttpSession session) {
        TbUser user = (TbUser) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        Long postId = Long.valueOf(data.get("postId").toString());
        String content = (String) data.get("content");

        if (content == null || content.trim().isEmpty()) {
            return Result.error("回复内容不能为空");
        }

        // 创建回复
        TbReply reply = new TbReply();
        reply.setPostId(postId);
        reply.setUserId(user.getId());
        reply.setContent(content);
        reply.setParentId(0L);
        reply.setStatus(1);
        reply.setCreateTime(new Date());

        tbReplyMapper.insert(reply);

        // ✅ 自动修复：统计该帖子的真实回复数并更新
        LambdaQueryWrapper<TbReply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbReply::getPostId, postId)
                .eq(TbReply::getStatus, 1);
        Long realReplyCount = tbReplyMapper.selectCount(wrapper);

        TbPost post = tbPostMapper.selectById(postId);
        post.setReplyCount(realReplyCount.intValue());
        tbPostMapper.updateById(post);

        System.out.println("帖子 " + postId + " 回复数已更新为: " + realReplyCount);

        return Result.success("回复成功");
    }


    // 创建帖子
    @PostMapping("/post/create")
    @ResponseBody
    public Result<Long> createPost(@RequestBody Map<String, Object> data, HttpSession session) {
        TbUser user = (TbUser) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        String title = (String) data.get("title");
        String content = (String) data.get("content");

        // 验证
        if (title == null || title.trim().isEmpty()) {
            return Result.error("请输入帖子标题");
        }
        if (title.length() < 5) {
            return Result.error("标题长度不能少于5个字");
        }
        if (content == null || content.trim().isEmpty()) {
            return Result.error("请输入帖子内容");
        }

        // 创建帖子
        TbPost post = new TbPost();
        post.setTitle(title);
        post.setContent(content);
        post.setUserId(user.getId());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setReplyCount(0);
        post.setIsTop(0);
        post.setStatus(1);
        post.setCreateTime(new Date());
        post.setUpdateTime(new Date());

        tbPostMapper.insert(post);

        System.out.println("新帖发布: " + title + " by " + user.getUsername());

        return Result.success("发布成功", post.getId());
    }

    // 获取用户发布的帖子
    @GetMapping("/user/posts")
    @ResponseBody
    public Result<Map<String, Object>> getUserPosts(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 分页查询用户的帖子
        Page<TbPost> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TbPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbPost::getUserId, userId)
                .eq(TbPost::getStatus, 1)
                .orderByDesc(TbPost::getCreateTime);

        Page<TbPost> postPage = tbPostMapper.selectPage(pageParam, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", postPage.getRecords());
        result.put("total", postPage.getTotal());
        result.put("currentPage", postPage.getCurrent());
        result.put("totalPages", postPage.getPages());

        return Result.success("获取成功", result);
    }

    // 管理员登录
    @PostMapping("/admin/login")
    @ResponseBody
    public Result<TbUser> adminLogin(@RequestBody Map<String, String> data, HttpSession session) {
        String username = data.get("username");
        String password = data.get("password");

        // 查询用户
        LambdaQueryWrapper<TbUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbUser::getUsername, username);
        TbUser user = tbUserMapper.selectOne(wrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!"admin".equals(user.getRole())) {
            return Result.error("无管理员权限");
        }

        if (passwordEncoder.matches(password, user.getPassword())) {
            session.setAttribute("user", user);
            session.setAttribute("role", user.getRole());
            return Result.success("登录成功", user);
        } else {
            return Result.error("密码错误");
        }
    }
}