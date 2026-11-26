package com.example.market.common.interceptor;

import com.example.market.common.BizException;
import com.example.market.common.JwtUtil;
import com.example.market.common.UserContext;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/auth/")) {
            return true;
        }
        if ("GET".equalsIgnoreCase(request.getMethod())
                && (uri.startsWith("/api/products") || uri.startsWith("/api/shops/"))) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            throw new BizException(401, "未登录或令牌缺失");
        }
        try {
            Claims claims = jwtUtil.parse(token.substring(7));
            Object uid = claims.get("userId");
            Object role = claims.get("role");
            UserContext.set(
                    uid == null ? null : Long.valueOf(uid.toString()),
                    role == null ? null : Integer.valueOf(role.toString())
            );
        } catch (Exception e) {
            throw new BizException(401, "登录已过期，请重新登录");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
