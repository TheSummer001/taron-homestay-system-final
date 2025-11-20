package com.toran.homestay.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
/**
 * 作者: toran
 * 时间: 2025/11/20 19:51
 * 描述:
 */


@Component
public class JwtUtil {

    // 密钥，生产环境应从配置中心获取
    @Value("${jwt.secret:default-secret-key-for-taron-homestay-project-1234567890}")
    private String secret;

    // Token 有效期（单位：毫秒），设置为 7 天
    @Value("${jwt.expiration:604800000}")
    private long expiration;

    private Key key;

    // 初始化密钥
    @PostConstruct
    public void init() {
        // 确保密钥长度满足HS256算法要求 (256 bits / 32 bytes)
        key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * 生成 JWT Token
     * @param userId 用户ID
     * @param username 用户名
     * @return 生成的 JWT 字符串
     */
    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);

        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims) // 设置自定义载荷
                .setSubject(username) // 设置主题（这里是用户名）
                .setIssuedAt(now) // 签发时间
                .setExpiration(expirationDate) // 过期时间
                .signWith(key, SignatureAlgorithm.HS256) // 签名算法和密钥
                .compact();
    }

    /**
     * 从 Token 中获取 Claims
     * @param token JWT Token 字符串
     * @return Claims 对象
     */
    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            // Token 过期、签名错误等
            return null;
        }
    }

    /**
     * 从 Token 中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null && claims.containsKey("userId")) {
            // JWT 默认将数字解析为 Integer，需转换为 Long
            return Long.valueOf(claims.get("userId").toString());
        }
        return null;
    }
}