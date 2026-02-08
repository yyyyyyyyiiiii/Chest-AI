package com.gy.config;

import com.gy.common.context.UserContext;
import com.gy.common.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 认证拦截器
 * <p>
 * 负责从请求头中解析 JWT Token，并将用户信息存入 ThreadLocal
 * </p>
 *
 * @author gy
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {
    
    private final JwtUtil jwtUtil;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 请求直接放行（跨域预检）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        // 登录接口和公开接口直接放行
        String uri = request.getRequestURI();
        if (isPublicUri(uri)) {
            return true;
        }
        
        // 从请求头获取 Token
        String token = getTokenFromRequest(request);
        if (!StringUtils.hasText(token)) {
            log.warn("请求缺少认证Token: {}", uri);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        
        try {
            // 验证并解析 Token
            String username = jwtUtil.getUsernameFromToken(token);
            Long userId = jwtUtil.getUserIdFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);
            
            // 验证 Token 有效性
            if (!jwtUtil.validateToken(token, username)) {
                log.warn("Token 验证失败: username={}, uri={}", username, uri);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
            
            // 将用户信息存入 ThreadLocal
            UserContext.setCurrentUserId(userId);
            UserContext.setCurrentUsername(username);
            
            log.debug("Token 验证成功: userId={}, username={}, role={}, uri={}", 
                     userId, username, role, uri);
            
            return true;
            
        } catch (Exception e) {
            log.error("Token 解析失败: token={}, error={}", token, e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求完成后清理 ThreadLocal，防止内存泄漏
        UserContext.clear();
    }
    
    /**
     * 从请求头中获取 Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    
    /**
     * 判断是否为公开 URI（无需认证）
     */
    private boolean isPublicUri(String uri) {
        // 去掉 context-path
        String path = uri.replace("/api", "");
        
        return path.startsWith("/user/login") ||           // 登录接口
               path.startsWith("/doc.html") ||            // Swagger UI
               path.startsWith("/v3/api-docs") ||         // OpenAPI 文档
               path.startsWith("/webjars/") ||            // Swagger 静态资源
               path.startsWith("/swagger-ui/") ||         // Swagger UI 资源
               path.startsWith("/favicon.ico");           // favicon
    }
}