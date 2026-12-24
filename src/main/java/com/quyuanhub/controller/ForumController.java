package com.quyuanhub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quyuanhub.entity.TbPost;
import com.quyuanhub.entity.TbReply;
import com.quyuanhub.entity.TbUser;
import com.quyuanhub.mapper.TbPostMapper;
import com.quyuanhub.mapper.TbReplyMapper;
import com.quyuanhub.mapper.TbUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ForumController {

    @Autowired
    private TbPostMapper tbPostMapper;
    
    @Autowired
    private TbReplyMapper tbReplyMapper;
    
    @Autowired
    private TbUserMapper tbUserMapper;

    @GetMapping("/forum/list")
    public String forumList(
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "1") int page,
            HttpSession session,
            Model model) {
        
        System.out.println("=== ForumController 被调用 ===");
        
        // 获取当前用户
        TbUser currentUser = (TbUser) session.getAttribute("user");
        model.addAttribute("currentUser", currentUser);
        
        // 构建查询条件
        LambdaQueryWrapper<TbPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbPost::getStatus, 1);
        
        // 排序
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(TbPost::getViewCount);
        } else if ("newest".equals(sort)) {
            wrapper.orderByDesc(TbPost::getCreateTime);
        } else {
            wrapper.orderByDesc(TbPost::getIsTop).orderByDesc(TbPost::getCreateTime);
        }
        
        // 分页
        Page<TbPost> pageParam = new Page<>(page, 10);
        Page<TbPost> postPage = tbPostMapper.selectPage(pageParam, wrapper);
        
        // 为每个帖子补充作者名和最后回复信息
        for (TbPost post : postPage.getRecords()) {
            // 获取作者名
            TbUser author = tbUserMapper.selectById(post.getUserId());
            post.setAuthorName(author != null ? author.getUsername() : "未知");
            
            // 获取最后回复
            LambdaQueryWrapper<TbReply> replyWrapper = new LambdaQueryWrapper<>();
            replyWrapper.eq(TbReply::getPostId, post.getId())
                    .orderByDesc(TbReply::getCreateTime)
                    .last("LIMIT 1");
            TbReply lastReply = tbReplyMapper.selectOne(replyWrapper);
            if (lastReply != null) {
                TbUser replyUser = tbUserMapper.selectById(lastReply.getUserId());
                post.setLastReplyUserName(replyUser != null ? replyUser.getUsername() : "未知");
                post.setLastReplyTime(lastReply.getCreateTime());
            }
        }
        
        model.addAttribute("posts", postPage.getRecords());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", postPage.getPages());
        model.addAttribute("sortType", sort != null ? sort : "default");
        
        return "forumlist";
    }

    @GetMapping("/forum/detail/{id}")
    public String forumDetail(@PathVariable Long id,
                              @RequestParam(defaultValue = "1") int page,
                              Model model) {
        // 查询帖子
        TbPost post = tbPostMapper.selectById(id);
        if (post == null) return "redirect:/forum/list";

        // 更新浏览量
        post.setViewCount(post.getViewCount() + 1);
        tbPostMapper.updateById(post);

        // 获取作者信息
        TbUser author = tbUserMapper.selectById(post.getUserId());
        post.setAuthorName(author != null ? author.getUsername() : "未知");

        // 获取回复列表
        Page<TbReply> pageParam = new Page<>(page, 20);
        LambdaQueryWrapper<TbReply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbReply::getPostId, id)
                .eq(TbReply::getStatus, 1)
                .orderByAsc(TbReply::getCreateTime);
        Page<TbReply> replyPage = tbReplyMapper.selectPage(pageParam, wrapper);

        // 设置回复的楼层和作者名
        int startFloor = (page - 1) * 20 + 1;
        List<TbReply> replies = replyPage.getRecords();
        for (int i = 0; i < replies.size(); i++) {
            TbReply reply = replies.get(i);
            reply.setFloor(startFloor + i);
            TbUser replyAuthor = tbUserMapper.selectById(reply.getUserId());
            reply.setAuthorName(replyAuthor != null ? replyAuthor.getUsername() : "未知");
        }

        model.addAttribute("post", post);
        model.addAttribute("replies", replies);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", replyPage.getPages());
        model.addAttribute("totalReplies", replyPage.getTotal());

        return "forum-detail";
    }

    @GetMapping("/forum/create")
    public String createPost() {
        return "create";
    }
}