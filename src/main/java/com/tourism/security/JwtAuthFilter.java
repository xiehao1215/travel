package com.tourism.security;

import cn.hutool.json.JSONUtil;
import com.tourism.common.Result;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@Order(1)
public class JwtAuthFilter implements Filter {

    private final JwtUtil jwtUtil;

    private static final List<String> WHITE_LIST = List.of(
            "/api/user/login",
            "/api/user/register",
            "/api/attraction/**",
            "/api/swagger-ui/**",
            "/api/v3/api-docs/**",
            "/api/uploads/**"
    );

    private final AntPathMatcher matcher = new AntPathMatcher();

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI();

        // 白名单放行
        for (String pattern : WHITE_LIST) {
            if (matcher.match(pattern, path)) {
                chain.doFilter(request, response);
                return;
            }
        }

        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeUnauthorized(res, "缺少认证令牌");
            return;
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            writeUnauthorized(res, "令牌无效或已过期");
            return;
        }

        Long userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);

        // 将用户信息存入请求属性
        req.setAttribute("userId", userId);
        req.setAttribute("username", username);

        chain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse res, String message) throws IOException {
        res.setContentType("application/json;charset=utf-8");
        res.setStatus(401);
        res.getWriter().write(JSONUtil.toJsonStr(Result.unauthorized(message)));
    }
}
