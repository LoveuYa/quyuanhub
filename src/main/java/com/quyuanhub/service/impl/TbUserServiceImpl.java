package com.quyuanhub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quyuanhub.entity.TbUser;
import com.quyuanhub.service.TbUserService;
import com.quyuanhub.mapper.TbUserMapper;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Date;
import java.util.UUID;

@Service
public class TbUserServiceImpl extends ServiceImpl<TbUserMapper, TbUser>
        implements TbUserService{

    @Autowired
    private TbUserMapper tbUserMapper;

    // BCrypt 密码加密器
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${avatar.upload-path:D:/AAA/quyuanhub/uploads/avatars/}")
    private String uploadPath;

    @Value("${avatar.access-url:/uploads/avatars/}")
    private String accessUrl;

    @Value("${avatar.width:200}")
    private int targetWidth;

    @Value("${avatar.height:200}")
    private int targetHeight;

    @Override
    public TbUser login(String username, String password) {
        // 1. 根据用户名查询用户
        TbUser user = findByUsername(username);

        // 2. 检查用户是否存在
        if (user == null) {
            return null;
        }

        // 3. 检查用户状态（是否被禁用）
        if (user.getStatus() != null && user.getStatus() == 0) {
            return null;
        }

        // 4. 使用 BCrypt 验证密码
        if (passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }

        return null;
    }

    @Override
    public TbUser findByUsername(String username) {
        LambdaQueryWrapper<TbUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbUser::getUsername, username);
        return tbUserMapper.selectOne(wrapper);
    }

    @Override
    public TbUser findById(Long id) {
        return tbUserMapper.selectById(id);
    }

    @Override
    public void updateAvatar(Long userId, String avatarUrl) {
        TbUser user = new TbUser();
        user.setId(userId);
        user.setAvatar(avatarUrl);
        user.setUpdateTime(new Date());
        tbUserMapper.updateById(user);
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        try {
            TbUser user = findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }

            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new RuntimeException("只能上传图片文件");
            }

            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            } else {
                extension = ".jpg";
            }
            String newFilename = UUID.randomUUID().toString() + extension;
            String filePath = uploadPath + newFilename;

            File destFile = new File(filePath);
            Thumbnails.of(file.getInputStream())
                    .size(targetWidth, targetHeight)
                    .keepAspectRatio(true)
                    .outputQuality(0.9)
                    .toFile(destFile);

            String oldAvatar = user.getAvatar();
            if (oldAvatar != null && !oldAvatar.isEmpty()) {
                String oldFilename = oldAvatar.substring(oldAvatar.lastIndexOf("/") + 1);
                File oldFile = new File(uploadPath + oldFilename);
                if (oldFile.exists()) {
                    oldFile.delete();
                }
            }

            String avatarUrl = accessUrl + newFilename;
            updateAvatar(userId, avatarUrl);

            return avatarUrl;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("头像上传失败：" + e.getMessage());
        }
    }

    @Override
    public boolean updateProfile(Long userId, String nickname, String email, String phone, String signature) {
        TbUser user = new TbUser();
        user.setId(userId);
        user.setNickname(nickname);
        user.setEmail(email);
        user.setPhone(phone);
        user.setSignature(signature);
        user.setUpdateTime(new Date());

        int result = tbUserMapper.updateById(user);
        return result > 0;
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        TbUser user = findById(userId);
        if (user == null) {
            return false;
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }

        // 加密新密码
        String encodedNewPassword = passwordEncoder.encode(newPassword);

        TbUser updateUser = new TbUser();
        updateUser.setId(userId);
        updateUser.setPassword(encodedNewPassword);
        updateUser.setUpdateTime(new Date());

        int result = tbUserMapper.updateById(updateUser);
        return result > 0;
    }

    @Override
    public boolean register(TbUser user) {
        System.out.println("=== register 方法开始 ===");
        System.out.println("用户名: " + user.getUsername());
        System.out.println("邮箱: " + user.getEmail());
        System.out.println("密码原始: " + user.getPassword());

        // 1. 检查用户名是否已存在
        TbUser existUser = findByUsername(user.getUsername());
        if (existUser != null) {
            System.out.println("用户名已存在: " + user.getUsername());
            return false;
        }
        System.out.println("用户名可用");

        // 2. 检查邮箱是否已存在
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            TbUser existEmail = findByEmail(user.getEmail());
            if (existEmail != null) {
                System.out.println("邮箱已存在: " + user.getEmail());
                return false;
            }
        }
        System.out.println("邮箱可用");

        // 3. 加密密码
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        System.out.println("密码已加密: " + encodedPassword);

        // 4. 设置默认值
        user.setRole("user");
        user.setStatus(1);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        System.out.println("默认值已设置 - role: " + user.getRole() + ", status: " + user.getStatus());

        // 5. 保存用户
        System.out.println("准备执行 insert...");
        int result = tbUserMapper.insert(user);
        System.out.println("insert 返回结果: " + result);
        System.out.println("生成的自增ID: " + user.getId());

        return result > 0;
    }

    @Override
    public TbUser findByEmail(String email) {
        LambdaQueryWrapper<TbUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbUser::getEmail, email);
        return tbUserMapper.selectOne(wrapper);
    }
}