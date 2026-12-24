package com.quyuanhub.controller;

import com.quyuanhub.entity.TbUser;
import com.quyuanhub.mapper.TbUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.servlet.http.HttpSession;

@Controller
public class PageController {

    @Autowired
    private TbUserMapper tbUserMapper;

    @GetMapping("/")
    public String index() {
        return "index";
    }

//    @GetMapping("/video/list")
//    public String videoList() {
//        return "videolist";
//    }

//    @GetMapping("/video/article")
//    public String articleList() {
//        return "articlelist";
//    }

//    @GetMapping("/forum/list")
//    public String forumList() {
//        return "forumlist";
//    }

//    @GetMapping("/resource/list")
//    public String resourceList() {
//        return "resourcelist";
//    }

    @GetMapping("/user/login")
    public String login() {
        return "login";
    }

    @GetMapping("/user/register")
    public String register() {
        return "register";
    }

    // ✅ 修复：正确传递 user 数据到页面
    @GetMapping("/user/profile")
    public String profile(HttpSession session, Model model) {
        TbUser user = (TbUser) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }
        // 从数据库获取最新用户信息
        TbUser freshUser = tbUserMapper.selectById(user.getId());
        model.addAttribute("user", freshUser);
        return "profile";
    }

    @GetMapping("/create")
    public String create() {
        return "create";
    }

}