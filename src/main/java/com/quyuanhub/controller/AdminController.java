package com.quyuanhub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quyuanhub.entity.*;
import com.quyuanhub.mapper.*;
import com.quyuanhub.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private TbUserMapper tbUserMapper;

    @Autowired
    private TbArticleMapper tbArticleMapper;

    @Autowired
    private TbVideoMapper tbVideoMapper;

    @Autowired
    private TbPostMapper tbPostMapper;

    @Autowired
    private TbReplyMapper tbReplyMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ========== 页面跳转 ==========

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users() {
        return "admin/users";
    }

    @GetMapping("/articles")
    public String articles() {
        return "admin/articles";
    }

    @GetMapping("/videos")
    public String videos() {
        return "admin/videos";
    }

    @GetMapping("/forums")
    public String forums() {
        return "admin/forums";
    }

    @GetMapping("/replies")
    public String replies() {
        return "admin/replies";
    }

    @GetMapping("/settings")
    public String settings() {
        return "admin/settings";
    }

    // ========== 管理员登录 API ==========

    @PostMapping("/api/login")
    @ResponseBody
    public Result<TbUser> adminLogin(@RequestBody Map<String, String> data, HttpSession session) {
        String username = data.get("username");
        String password = data.get("password");

        LambdaQueryWrapper<TbUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbUser::getUsername, username);
        TbUser user = tbUserMapper.selectOne(wrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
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

    @PostMapping("/api/logout")
    @ResponseBody
    public Result<String> adminLogout(HttpSession session) {
        session.invalidate();
        return Result.success("退出成功");
    }

    // ========== 用户管理 API ==========

    @GetMapping("/api/users")
    @ResponseBody
    public Result<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        Page<TbUser> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TbUser> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(TbUser::getUsername, keyword).or().like(TbUser::getNickname, keyword);
        }
        if (status != null) {
            wrapper.eq(TbUser::getStatus, status);
        }
        wrapper.orderByDesc(TbUser::getCreateTime);

        Page<TbUser> userPage = tbUserMapper.selectPage(pageParam, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", userPage.getRecords());
        result.put("total", userPage.getTotal());
        result.put("pages", userPage.getPages());
        result.put("current", userPage.getCurrent());

        return Result.success("获取成功", result);
    }

    @PostMapping("/api/users/status")
    @ResponseBody
    public Result<String> updateUserStatus(@RequestBody Map<String, Object> data) {
        Long userId = Long.valueOf(data.get("userId").toString());
        Integer status = (Integer) data.get("status");

        TbUser user = new TbUser();
        user.setId(userId);
        user.setStatus(status);
        tbUserMapper.updateById(user);

        return Result.success(status == 1 ? "用户已启用" : "用户已禁用");
    }

    @PostMapping("/api/users/reset-password")
    @ResponseBody
    public Result<String> resetUserPassword(@RequestBody Map<String, Object> data) {
        Long userId = Long.valueOf(data.get("userId").toString());
        String defaultPassword = "123456";

        TbUser user = new TbUser();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(defaultPassword));
        tbUserMapper.updateById(user);

        return Result.success("密码已重置为: " + defaultPassword);
    }

    @PostMapping("/api/users/delete")
    @ResponseBody
    public Result<String> deleteUser(@RequestBody Map<String, Object> data) {
        Long userId = Long.valueOf(data.get("userId").toString());
        tbUserMapper.deleteById(userId);
        return Result.success("用户已删除");
    }

    // ========== 资讯管理 API ==========

    @GetMapping("/api/articles")
    @ResponseBody
    public Result<Map<String, Object>> getArticleList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        Page<TbArticle> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TbArticle> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(TbArticle::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(TbArticle::getStatus, status);
        }
        wrapper.orderByDesc(TbArticle::getCreateTime);

        Page<TbArticle> articlePage = tbArticleMapper.selectPage(pageParam, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", articlePage.getRecords());
        result.put("total", articlePage.getTotal());
        result.put("pages", articlePage.getPages());
        result.put("current", articlePage.getCurrent());

        return Result.success("获取成功", result);
    }

    @PostMapping("/api/articles/delete")
    @ResponseBody
    public Result<String> deleteArticle(@RequestBody Map<String, Object> data) {
        Long articleId = Long.valueOf(data.get("articleId").toString());
        tbArticleMapper.deleteById(articleId);
        return Result.success("资讯已删除");
    }

    // ========== 视频管理 API ==========

    @GetMapping("/api/videos")
    @ResponseBody
    public Result<Map<String, Object>> getVideoList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        Page<TbVideo> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TbVideo> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(TbVideo::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(TbVideo::getStatus, status);
        }
        wrapper.orderByDesc(TbVideo::getCreateTime);

        Page<TbVideo> videoPage = tbVideoMapper.selectPage(pageParam, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", videoPage.getRecords());
        result.put("total", videoPage.getTotal());
        result.put("pages", videoPage.getPages());
        result.put("current", videoPage.getCurrent());

        return Result.success("获取成功", result);
    }

    @PostMapping("/api/videos/delete")
    @ResponseBody
    public Result<String> deleteVideo(@RequestBody Map<String, Object> data) {
        Long videoId = Long.valueOf(data.get("videoId").toString());
        tbVideoMapper.deleteById(videoId);
        return Result.success("视频已删除");
    }

    // ========== 论坛管理 API ==========

    @GetMapping("/api/posts")
    @ResponseBody
    public Result<Map<String, Object>> getPostList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        Page<TbPost> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TbPost> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(TbPost::getTitle, keyword);
        }
        wrapper.orderByDesc(TbPost::getCreateTime);

        Page<TbPost> postPage = tbPostMapper.selectPage(pageParam, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", postPage.getRecords());
        result.put("total", postPage.getTotal());
        result.put("pages", postPage.getPages());
        result.put("current", postPage.getCurrent());

        return Result.success("获取成功", result);
    }

    @PostMapping("/api/posts/top")
    @ResponseBody
    public Result<String> topPost(@RequestBody Map<String, Object> data) {
        Long postId = Long.valueOf(data.get("postId").toString());
        Integer isTop = (Integer) data.get("isTop");

        TbPost post = new TbPost();
        post.setId(postId);
        post.setIsTop(isTop);
        tbPostMapper.updateById(post);

        return Result.success(isTop == 1 ? "帖子已置顶" : "已取消置顶");
    }

    @PostMapping("/api/posts/delete")
    @ResponseBody
    public Result<String> deletePost(@RequestBody Map<String, Object> data) {
        Long postId = Long.valueOf(data.get("postId").toString());

        TbPost post = new TbPost();
        post.setId(postId);
        post.setStatus(0);
        tbPostMapper.updateById(post);

        return Result.success("帖子已删除");
    }

    // ========== 回复管理 API ==========

    @GetMapping("/api/replies")
    @ResponseBody
    public Result<Map<String, Object>> getReplyList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size) {

        Page<TbReply> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TbReply> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TbReply::getCreateTime);

        Page<TbReply> replyPage = tbReplyMapper.selectPage(pageParam, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", replyPage.getRecords());
        result.put("total", replyPage.getTotal());
        result.put("pages", replyPage.getPages());
        result.put("current", replyPage.getCurrent());

        return Result.success("获取成功", result);
    }

    @PostMapping("/api/replies/delete")
    @ResponseBody
    public Result<String> deleteReply(@RequestBody Map<String, Object> data) {
        Long replyId = Long.valueOf(data.get("replyId").toString());
        tbReplyMapper.deleteById(replyId);
        return Result.success("回复已删除");
    }

    // ========== 统计数据 API ==========

    @GetMapping("/api/statistics")
    @ResponseBody
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("userCount", tbUserMapper.selectCount(null));
        stats.put("articleCount", tbArticleMapper.selectCount(null));
        stats.put("videoCount", tbVideoMapper.selectCount(null));
        stats.put("postCount", tbPostMapper.selectCount(null));
        stats.put("replyCount", tbReplyMapper.selectCount(null));

        return Result.success("获取成功", stats);
    }

    // 检查管理员是否已登录
    @GetMapping("/api/check")
    @ResponseBody
    public Result<Boolean> checkLogin(HttpSession session) {
        TbUser user = (TbUser) session.getAttribute("user");
        String role = (String) session.getAttribute("role");
        boolean isLogin = (user != null && "admin".equals(role));
        return Result.success("", isLogin);
    }
}