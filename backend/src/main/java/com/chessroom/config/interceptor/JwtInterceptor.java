package com.chessroom.config.interceptor;

import com.chessroom.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.chessroom.dto.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${jwt.header}")
    private String header;

    @Value("${jwt.prefix}")
    private String prefix;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader(header);
        log.info("JwtInterceptor - URI: {}, Authorization Header: {}", request.getRequestURI(), authHeader);
        
        if (authHeader == null || !authHeader.startsWith(prefix)) {
            log.warn("JwtInterceptor - 未提供认证令牌或格式不正确, prefix expected: '{}'", prefix);
            sendError(response, "未提供认证令牌");
            return false;
        }

        String token = authHeader.substring(prefix.length());
        if (!jwtUtil.validateToken(token)) {
            sendError(response, "认证令牌无效或已过期");
            return false;
        }

        // 将用户信息存入request
        Long userId = jwtUtil.getUserId(token);
        String userType = jwtUtil.getUserType(token);
        request.setAttribute("userId", userId);
        request.setAttribute("userType", userType);

        return true;
    }

    private void sendError(HttpServletResponse response, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(Result.unauthorized(message)));
    }
}
