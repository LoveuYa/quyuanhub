package com.quyuanhub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quyuanhub.entity.TbArticle;
import com.quyuanhub.entity.TbCategoryArticle;
import com.quyuanhub.mapper.TbArticleMapper;
import com.quyuanhub.mapper.TbCategoryArticleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ArticleController {

    @Autowired
    private TbArticleMapper tbArticleMapper;

    @Autowired
    private TbCategoryArticleMapper tbCategoryArticleMapper;

    @GetMapping("/video/article")
    public String articleList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        System.out.println("=== ArticleController 被调用 ===");

        // 获取所有分类
        List<TbCategoryArticle> categories = tbCategoryArticleMapper.selectList(null);
        model.addAttribute("categories", categories);

        // 构建分类ID到名称的映射（分类表字段是 name）
        Map<Integer, String> categoryMap = new HashMap<>();
        for (TbCategoryArticle cat : categories) {
            categoryMap.put(cat.getId(), cat.getName());  // getName() 对应数据库的 name
        }

        // 构建查询条件
        LambdaQueryWrapper<TbArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbArticle::getStatus, 1);

        // 关键词搜索
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(TbArticle::getTitle, keyword);
            model.addAttribute("keyword", keyword);
        }

        // 排序
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(TbArticle::getViewCount);
        } else {
            wrapper.orderByDesc(TbArticle::getCreateTime);
        }

        // 分页
        Page<TbArticle> pageParam = new Page<>(page, 10);
        Page<TbArticle> articlePage = tbArticleMapper.selectPage(pageParam, wrapper);

        // 为每篇文章设置分类名称
        for (TbArticle article : articlePage.getRecords()) {
            String categoryName = categoryMap.get(article.getCategoryId());
            article.setCategoryName(categoryName != null ? categoryName : "其他");
        }

        model.addAttribute("articles", articlePage.getRecords());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articlePage.getPages());
        model.addAttribute("totalCount", articlePage.getTotal());
        model.addAttribute("sort", sort != null ? sort : "latest");

        return "articlelist";
    }

    @GetMapping("/article/detail/{id}")
    public String articleDetail(@PathVariable Long id, Model model) {
        // 查询资讯详情
        TbArticle article = tbArticleMapper.selectById(id);
        if (article == null) return "redirect:/article/list";

        // 更新阅读量
        article.setViewCount(article.getViewCount() + 1);
        tbArticleMapper.updateById(article);

        // 获取分类名称
        TbCategoryArticle category = tbCategoryArticleMapper.selectById(article.getCategoryId());
        article.setCategoryName(category != null ? category.getName() : "未知");

        // 获取相关推荐（同分类）
        LambdaQueryWrapper<TbArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbArticle::getCategoryId, article.getCategoryId())
                .ne(TbArticle::getId, id)
                .eq(TbArticle::getStatus, 1)
                .orderByDesc(TbArticle::getViewCount)
                .last("LIMIT 5");
        List<TbArticle> relatedArticles = tbArticleMapper.selectList(wrapper);

        // 获取热门资讯
        LambdaQueryWrapper<TbArticle> hotWrapper = new LambdaQueryWrapper<>();
        hotWrapper.eq(TbArticle::getStatus, 1)
                .orderByDesc(TbArticle::getViewCount)
                .last("LIMIT 10");
        List<TbArticle> hotArticles = tbArticleMapper.selectList(hotWrapper);

        model.addAttribute("article", article);
        model.addAttribute("relatedArticles", relatedArticles);
        model.addAttribute("hotArticles", hotArticles);

        return "article-detail";
    }
}