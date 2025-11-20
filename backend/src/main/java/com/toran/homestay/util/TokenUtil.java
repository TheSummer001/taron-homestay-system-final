package com.toran.homestay.util;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:46
 * 描述:
 */


public class TokenUtil {

    // 登录接口返回的模拟 Token 前缀
    private static final String BEARER_PREFIX = "Bearer fake-token-";

    /**
     * 从 Authorization Header 中解析出用户ID。
     * 实际项目中，这里是 JWT 的解析和验证逻辑。
     * * @param authorizationHeader 完整的 Authorization 头字符串，例如: "Bearer fake-token-1"
     * @return 解析出的用户ID，如果解析失败或格式不正确，则返回 null。
     */
    public static Long getUserIdFromToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            return null;
        }

        try {
            // 移除 "Bearer fake-token-" 前缀
            String userIdStr = authorizationHeader.substring(BEARER_PREFIX.length());
            return Long.parseLong(userIdStr);
        } catch (Exception e) {
            // 解析失败（例如：ID部分不是数字）
            System.err.println("Error parsing token: " + e.getMessage());
            return null;
        }
    }
}
