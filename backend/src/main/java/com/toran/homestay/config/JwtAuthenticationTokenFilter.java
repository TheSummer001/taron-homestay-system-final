package com.toran.homestay.config;

import com.toran.homestay.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 1. 获取请求头中的 Authorization
        String token = request.getHeader("Authorization");

        // 2. 判断是否包含 Bearer 前缀
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            // 去掉 "Bearer "
            token = token.substring(7);

            // 3. 解析 Token 获取 UserID
            Long userId = jwtUtil.getUserIdFromToken(token);

            // 4. 如果解析成功，且当前上下文还没有认证信息
            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 5. 手动构建一个已认证的 Authentication 对象
                // 这里我们将 userId 存入 principal，credentials 为 null，authorities 为空列表
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, new ArrayList<>());

                // 6. 将认证信息存入 Spring Security 上下文
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // 7. 放行，继续下一个过滤器
        filterChain.doFilter(request, response);
    }
}