package com.quyuanhub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${avatar.upload-path:D:/AAA/quyuanhub/uploads/avatars/}")
    private String uploadPath;

    @Value("${avatar.access-url:/uploads/avatars/}")
    private String accessUrl;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册登录拦截器
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/**")  // 拦截所有请求
                .excludePathPatterns(    // 排除以下路径
                        "/user/login",           // 登录页面 GET
                        "/user/register",        // 注册页面 GET
                        "/api/**",               // ✅ 新增：放行所有 API 接口
                        "/css/**",               // CSS 静态资源
                        "/js/**",                // JS 静态资源
                        "/images/**",            // 图片资源
                        "/uploads/**",           // 上传文件资源
                        "/favicon.ico"           // 网站图标
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 头像上传目录映射
        registry.addResourceHandler(accessUrl + "**")
                .addResourceLocations("file:" + uploadPath);

        // 静态资源映射
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/");
        registry.addResourceHandler("/fonts/**")
                .addResourceLocations("classpath:/static/fonts/");
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");
    }
}