package com.gy.config;

import cn.dev33.satoken.stp.StpUtil;
import com.gy.common.context.UserContext;
import com.gy.common.result.Result;
import com.gy.common.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT + Sa-Token 认证拦截器
 * <p>
 * 1. 解析 JWT Token 获取用户信息
 * 2. 使用 Sa-Token 检查 Redis 会话是否存在（支持踢人下线）
 * 3. 双重验证确保安全
 * </p>
 *
 * @author gy
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) throws Exception {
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
            writeUnauthorizedResponse(response, "请先登录");
            return false;
        }

        try {
            // 1. 验证并解析 JWT Token
            String username = jwtUtil.getUsernameFromToken(token);
            Long userId = jwtUtil.getUserIdFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);

            // 2. 验证 JWT Token 有效性（过期时间等）
            if (!jwtUtil.validateToken(token, username)) {
                log.warn("JWT Token 验证失败: username={}, uri={}", username, uri);
                writeUnauthorizedResponse(response, "登录已过期，请重新登录");
                return false;
            }

            // 3. 使用 Sa-Token 检查 Redis 会话是否存在（支持踢人下线）
            // 将 userId 转为 String 作为 Sa-Token 的 loginId
            String loginId = String.valueOf(userId);
            if (!StpUtil.isLogin(loginId)) {
                log.warn("Sa-Token 会话不存在，用户可能已被踢出: userId={}, username={}, uri={}", userId, username, uri);
                writeUnauthorizedResponse(response, "登录状态已失效，请重新登录");
                return false;
            }

            // 4. 将用户信息存入 ThreadLocal
            UserContext.setCurrentUserId(userId);
            UserContext.setCurrentUsername(username);
            UserContext.setCurrentRole(role);

            log.debug("认证成功: userId={}, username={}, role={}, uri={}",
                    userId, username, role, uri);

            return true;

        } catch (Exception e) {
            log.error("Token 解析失败: token={}, error={}", token, e.getMessage());
            writeUnauthorizedResponse(response, "Token 无效");
            return false;
        }
    }

    @Override
    public void afterCompletion(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler, Exception ex) throws Exception {
        // 请求完成后清理 ThreadLocal，防止内存泄漏
        UserContext.clear();
    }

    /**
     * 写入未认证响应
     */
    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.fail(401, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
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
               path.startsWith("/user/logout") ||          // 登出接口
               path.startsWith("/user/register") ||        // 注册接口
               path.startsWith("/user/captcha") ||         // 验证码接口
               path.startsWith("/doc.html") ||            // Swagger UI
               path.startsWith("/v3/api-docs") ||         // OpenAPI 文档
               path.startsWith("/webjars/") ||            // Swagger 静态资源
               path.startsWith("/swagger-ui/") ||         // Swagger UI 资源
               path.startsWith("/favicon.ico");           // favicon
    }
}