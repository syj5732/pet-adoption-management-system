package com.pet.adopt.common;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

/**
 * JWT工具类（基于Hutool）
 * 用于生成、解析和验证JWT令牌
 */
@Component
public class JwtUtil {

    private static final String SECRET_KEY = loadSigningKey();

    private static String loadSigningKey() {
        String key = System.getenv("JWT_SECRET");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Set JWT_SECRET before starting the application");
        }
        return key;
    }

    // 令牌有效期（默认7天，单位：毫秒）
    private static final long EXPIRATION_TIME = 7 * 24 * 60 * 60 * 1000;

    /**
     * 生成JWT令牌
     *
     * @param userId 用户ID
     * @param username 用户名
     * @return JWT令牌字符串
     */
    public static String generateToken(Long userId, String username) {
        return JWTUtil.createToken(
                Map.of(
                        "userId", userId,
                        "username", username
                ),
                SECRET_KEY.getBytes()
        );
    }

    /**
     * 生成JWT令牌（支持自定义claims和过期时间）
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param claims 自定义声明
     * @return JWT令牌字符串
     */
    public static String generateToken(Long userId, String username, Map<String, Object> claims) {
        // 构建payload
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("userId", userId);
        payload.put("username", username);

        // 添加自定义claims
        if (claims != null) {
            payload.putAll(claims);
        }

        // 设置过期时间
        payload.put(JWTPayload.EXPIRES_AT, new Date(System.currentTimeMillis() + EXPIRATION_TIME));

        return JWTUtil.createToken(payload, SECRET_KEY.getBytes());
    }

    /**
     * 解析JWT令牌，获取JWT对象
     *
     * @param token JWT令牌字符串
     * @return JWT对象
     */
    public static JWT parseToken(String token) {
        return JWTUtil.parseToken(token);
    }

    /**
     * 从令牌中获取用户ID
     *
     * @param token JWT令牌字符串
     * @return 用户ID
     */
    public static Long getUserIdFromToken(String token) {
        JWT jwt = parseToken(token);
        Object userId = jwt.getPayload("userId");
        return userId != null ? Long.valueOf(userId.toString()) : null;
    }

    /**
     * 从令牌中获取用户名
     *
     * @param token JWT令牌字符串
     * @return 用户名
     */
    public static String getUsernameFromToken(String token) {
        JWT jwt = parseToken(token);
        Object username = jwt.getPayload("username");
        return username != null ? username.toString() : null;
    }

    /**
     * 验证令牌是否有效
     *
     * @param token JWT令牌字符串
     * @return 是否有效
     */
    public static boolean validateToken(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            return jwt.setKey(SECRET_KEY.getBytes()).verify();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查令牌是否过期
     *
     * @param token JWT令牌字符串
     * @return 是否过期
     */
    public static boolean isTokenExpired(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            Object expiresAt = jwt.getPayload(JWTPayload.EXPIRES_AT);
            if (expiresAt == null) {
                return true;
            }
            // Hutool返回的是时间戳（Long类型）
            long expiresTime = Long.parseLong(expiresAt.toString());
            return expiresTime < System.currentTimeMillis();
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 刷新令牌（重新生成一个新的令牌）
     *
     * @param token 旧令牌
     * @return 新令牌
     */
    public static String refreshToken(String token) {
        Long userId = getUserIdFromToken(token);
        String username = getUsernameFromToken(token);
        return generateToken(userId, username);
    }

    /**
     * 从令牌中获取所有载荷数据
     *
     * @param token JWT令牌字符串
     * @return 载荷Map
     */
    public static Map<String, Object> getPayloads(String token) {
        JWT jwt = JWTUtil.parseToken(token);
        return jwt.getPayloads();
    }
}
