package com.quyuanhub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quyuanhub.entity.TbCategoryVideo;
import com.quyuanhub.entity.TbVideo;
import com.quyuanhub.mapper.TbCategoryVideoMapper;
import com.quyuanhub.mapper.TbVideoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class VideoController {

    @Autowired
    private TbVideoMapper tbVideoMapper;
    
    @Autowired
    private TbCategoryVideoMapper tbCategoryVideoMapper;

    @GetMapping("/video/list")
    public String videoList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "1") int page,
            Model model) {
        
        // 获取所有分类
        List<TbCategoryVideo> categories = tbCategoryVideoMapper.selectList(null);
        model.addAttribute("categories", categories);
        
        // 构建查询条件
        LambdaQueryWrapper<TbVideo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbVideo::getStatus, 1);
        
        // 分类筛选
        if (category != null && !category.isEmpty()) {
            wrapper.eq(TbVideo::getCategoryId, Integer.parseInt(category));
        }
        
        // 排序
        if ("view".equals(sort)) {
            wrapper.orderByDesc(TbVideo::getPlayCount);
        } else {
            wrapper.orderByDesc(TbVideo::getCreateTime);
        }
        
        // 分页
        Page<TbVideo> pageParam = new Page<>(page, 12);
        Page<TbVideo> videoPage = tbVideoMapper.selectPage(pageParam, wrapper);
        
        // 格式化时长（秒 -> mm:ss）
        for (TbVideo video : videoPage.getRecords()) {
            int minutes = video.getDuration() / 60;
            int seconds = video.getDuration() % 60;
            // 使用 ThreadLocal 或临时变量，这里简单处理
            video.setDurationStr(String.format("%d:%02d", minutes, seconds));
        }
        
        model.addAttribute("videos", videoPage.getRecords());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", videoPage.getPages());
        model.addAttribute("category", category);
        model.addAttribute("sort", sort != null ? sort : "comprehensive");
        
        return "videolist";
    }

    @GetMapping("/video/detail/{id}")
    public String videoDetail(@PathVariable Long id, Model model) {
        // 查询视频详情
        TbVideo video = tbVideoMapper.selectById(id);
        if (video == null) return "redirect:/video/list";

        // 获取分类名称
        TbCategoryVideo category = tbCategoryVideoMapper.selectById(video.getCategoryId());
        video.setCategoryName(category != null ? category.getName() : "未知");

        // 格式化时长
        int minutes = video.getDuration() / 60;
        int seconds = video.getDuration() % 60;
        video.setDurationStr(String.format("%d:%02d", minutes, seconds));

        // 更新播放量
        video.setPlayCount(video.getPlayCount() + 1);
        tbVideoMapper.updateById(video);

        // 获取相关视频（同分类）
        LambdaQueryWrapper<TbVideo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbVideo::getCategoryId, video.getCategoryId())
                .ne(TbVideo::getId, id)
                .eq(TbVideo::getStatus, 1)
                .orderByDesc(TbVideo::getPlayCount)
                .last("LIMIT 6");
        List<TbVideo> relatedVideos = tbVideoMapper.selectList(wrapper);

        model.addAttribute("video", video);
        model.addAttribute("relatedVideos", relatedVideos);

        return "video-detail";
    }
}