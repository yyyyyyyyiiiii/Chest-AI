package com.gy.common.context;

/**
 * 用户上下文
 * <p>
 * 用于在当前线程中存储和获取当前登录用户信息
 * 预留安全框架接口，后续可对接 Spring Security / Sa-Token 等
 * </p>
 *
 * @author gy
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前用户ID
     *
     * @param userId 用户ID
     */
    public static void setCurrentUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    /**
     * 获取当前用户ID
     * <p>
     * 注意：如果未登录则返回 null，业务层需要做空值判断
     * 后续对接安全框架后，此方法会从 SecurityContext 中获取
     * </p>
     *
     * @return 当前用户ID，未登录返回 null
     */
    public static Long getCurrentUserId() {
        Long userId = USER_ID_HOLDER.get();
        // TODO: 后续对接安全框架时，从 SecurityContext 获取
        // 如：SecurityContextHolder.getContext().getAuthentication().getPrincipal()
        return userId != null ? userId : getDefaultUserId();
    }

    /**
     * 设置当前用户名
     *
     * @param username 用户名
     */
    public static void setCurrentUsername(String username) {
        USERNAME_HOLDER.set(username);
    }

    /**
     * 获取当前用户名
     *
     * @return 当前用户名
     */
    public static String getCurrentUsername() {
        String username = USERNAME_HOLDER.get();
        return username != null ? username : "system";
    }

    /**
     * 设置当前用户角色
     *
     * @param role 角色
     */
    public static void setCurrentRole(String role) {
        ROLE_HOLDER.set(role);
    }

    /**
     * 获取当前用户角色
     *
     * @return 当前用户角色
     */
    public static String getCurrentRole() {
        String role = ROLE_HOLDER.get();
        return role != null ? role : "USER";
    }

    /**
     * 清除当前线程的用户信息（请求结束时调用，防止内存泄漏）
     */
    public static void clear() {
        USER_ID_HOLDER.remove();
        USERNAME_HOLDER.remove();
        ROLE_HOLDER.remove();
    }

    /**
     * 获取默认用户ID（系统操作或未登录时使用）
     * <p>
     * 开发阶段返回模拟用户ID，生产环境应返回 null 或抛出异常
     * </p>
     *
     * @return 默认用户ID
     */
    private static Long getDefaultUserId() {
        // 开发阶段模拟用户ID为 1（管理员）
        // TODO: 生产环境应改为 return null; 或抛出未登录异常
        return 1L;
    }
}
