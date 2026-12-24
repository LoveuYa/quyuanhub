package com.quyuanhub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quyuanhub.entity.TbCategoryResource;
import com.quyuanhub.entity.TbResource;
import com.quyuanhub.mapper.TbCategoryResourceMapper;
import com.quyuanhub.mapper.TbResourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.net.URLEncoder;
import java.util.List;

@Controller
public class ResourceController {

    @Autowired
    private TbResourceMapper tbResourceMapper;

    @Autowired
    private TbCategoryResourceMapper tbCategoryResourceMapper;

    // 文件上传根目录
    @Value("${file.upload-dir:D:/AAA/quyuanhub/uploads/}")
    private String uploadDir;

    @GetMapping("/resource/list")
    public String resourceList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String format,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        System.out.println("=== ResourceController 被调用 ===");

        // 获取所有分类
        List<TbCategoryResource> categories = tbCategoryResourceMapper.selectList(null);
        model.addAttribute("categories", categories);

        // 构建查询条件
        LambdaQueryWrapper<TbResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TbResource::getStatus, 1);

        // 分类筛选
        if (category != null && !category.isEmpty()) {
            wrapper.eq(TbResource::getCategoryId, getCategoryIdByCode(category));
        }

        // 格式筛选
        if (format != null && !format.isEmpty() && !"all".equals(format)) {
            wrapper.eq(TbResource::getFileType, format.toLowerCase());
        }

        // 关键词搜索
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(TbResource::getName, keyword);
            model.addAttribute("keyword", keyword);
        }

        // 排序
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(TbResource::getDownloadCount);
        } else if ("size".equals(sort)) {
            wrapper.orderByDesc(TbResource::getFileSize);
        } else {
            wrapper.orderByDesc(TbResource::getCreateTime);
        }

        // 分页
        Page<TbResource> pageParam = new Page<>(page, 12);
        Page<TbResource> resourcePage = tbResourceMapper.selectPage(pageParam, wrapper);

        // 格式化
        for (TbResource resource : resourcePage.getRecords()) {
            resource.setFileSizeStr(formatFileSize(resource.getFileSize()));
            resource.setFileFormat(resource.getFileType().toUpperCase());
            resource.setFileIcon(getFileIcon(resource.getFileType()));
        }

        // 获取热门资源
        LambdaQueryWrapper<TbResource> hotWrapper = new LambdaQueryWrapper<>();
        hotWrapper.eq(TbResource::getStatus, 1)
                .orderByDesc(TbResource::getDownloadCount)
                .last("LIMIT 10");
        List<TbResource> hotResources = tbResourceMapper.selectList(hotWrapper);
        for (TbResource hot : hotResources) {
            hot.setFileSizeStr(formatFileSize(hot.getFileSize()));
            hot.setFileFormat(hot.getFileType().toUpperCase());
        }

        // 统计
        long totalCount = tbResourceMapper.selectCount(wrapper);

        model.addAttribute("resources", resourcePage.getRecords());
        model.addAttribute("hotResources", hotResources);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", resourcePage.getPages());
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("category", category);
        model.addAttribute("sort", sort);
        model.addAttribute("format", format);

        return "resourcelist";
    }

    @RequestMapping(value = "/resource/download/{id}", method = {RequestMethod.GET, RequestMethod.POST})
    public void downloadResource(@PathVariable Long id, HttpServletResponse response) {
        try {
            TbResource resource = tbResourceMapper.selectById(id);
            if (resource == null || resource.getStatus() != 1) {
                response.setStatus(404);
                return;
            }

            // 更新下载次数
            resource.setDownloadCount(resource.getDownloadCount() + 1);
            tbResourceMapper.updateById(resource);

            // 构建文件路径
            String fileUrl = resource.getFileUrl();
            String filePath = uploadDir + fileUrl.replaceFirst("^/", "");
            File file = new File(filePath);

            if (!file.exists()) {
                response.setStatus(404);
                return;
            }

            // 文件名
            String extension = getExtensionByType(resource.getFileType());
            String fullFileName = resource.getName() + extension;

            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fullFileName, "UTF-8").replaceAll("\\+", "%20"));
            response.setContentLengthLong(file.length());

            // 输出文件（注意：不要重复写入）
            try (InputStream is = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                os.flush();
            }

            // 重要：调用后不要有额外的输出
            response.getWriter().flush();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getExtensionByType(String fileType) {
        if (fileType == null) return "";
        switch (fileType.toLowerCase()) {
            case "pdf": return ".pdf";
            case "doc": return ".doc";
            case "mp3": return ".mp3";
            case "mp4": return ".mp4";
            case "zip": return ".zip";
            default: return "";
        }
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024));
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }

    private String getFileIcon(String fileType) {
        if (fileType == null) return "fa-file";
        switch (fileType.toLowerCase()) {
            case "pdf": return "fa-file-pdf";
            case "doc": return "fa-file-word";
            case "mp3": return "fa-file-audio";
            case "mp4": return "fa-file-video";
            case "zip": return "fa-file-archive";
            default: return "fa-file";
        }
    }

    private String getExtension(String fileType) {
        if (fileType == null) return "";
        switch (fileType.toLowerCase()) {
            case "pdf": return ".pdf";
            case "doc": return ".doc";
            case "mp3": return ".mp3";
            case "mp4": return ".mp4";
            case "zip": return ".zip";
            default: return "";
        }
    }

    private Integer getCategoryIdByCode(String code) {
        switch (code) {
            case "score": return 1;
            case "script": return 2;
            case "audio": return 3;
            case "video": return 4;
            case "image": return 5;
            default: return null;
        }
    }
}