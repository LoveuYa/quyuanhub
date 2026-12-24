package com.quyuanhub.config;

import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();

        // 放行静态资源
        if (uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/images/") || uri.startsWith("/uploads/")) {
            return true;
        }

        // 放行普通用户登录注册
        if (uri.equals("/user/login") || uri.equals("/user/register")) {
            return true;
        }

        // 放行普通用户登录API
        if (uri.equals("/api/login")) {
            return true;
        }

        // ========== 管理员相关 ==========
        // 放行管理员登录页面和API
        if (uri.equals("/admin/login") || uri.equals("/admin/api/login")) {
            return true;
        }

        // 管理员API需要验证管理员权限
        if (uri.startsWith("/admin/api/")) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object role = session.getAttribute("role");
                if (role != null && "admin".equals(role)) {
                    return true;
                }
            }
            response.sendRedirect("/admin/login");
            return false;
        }

        // 管理员页面需要登录
        if (uri.startsWith("/admin/")) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("user") != null) {
                return true;
            }
            response.sendRedirect("/admin/login");
            return false;
        }

        // 检查普通用户是否已登录
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            return true;
        }

        response.sendRedirect("/user/login");
        return false;
    }
}