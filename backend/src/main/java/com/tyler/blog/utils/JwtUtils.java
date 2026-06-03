package com.tyler.blog.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类，用于生成和验证token
 */
@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    // 密钥，用于签名token
    private final Key secretKey;

    // token过期时间，默认24小时
    @Value("${jwt.expiration:86400000}")
    private long expiration;

    // 令牌前缀
    @Value("${jwt.tokenPrefix:Bearer }")
    private String tokenPrefix;

    /**
     * 构造方法，初始化密钥
     * @param secret JWT密钥，从配置文件读取
     */
    public JwtUtils(@Value("${jwt.secret}") String secret) {
        if (secret == null || secret.isBlank() || secret.equals("your-secret-key-for-jwt-token-generation-and-validation")) {
            throw new IllegalArgumentException("JWT secret 未配置或使用了默认值，请在 .env 中设置一个安全的随机密钥");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        logger.info("JwtUtils initialized with secret key");
    }

    /**
     * 生成token
     * @param userId 用户ID
     * @return token字符串
     */
    public String generateToken(Long userId) {
        // 创建token的声明
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("created", new Date());

        // 生成token
        String token = Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(secretKey)
                .compact();
        
        logger.debug("Generated token for userId: {}", userId);
        return token;
    }

    /**
     * 从token中获取用户ID
     * @param token token字符串
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        Long userId = null;
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims != null) {
                userId = Long.parseLong(claims.get("userId").toString());
            }
        } catch (Exception e) {
            logger.error("Error getting userId from token: {}", e.getMessage());
        }
        return userId;
    }

    /**
     * 从token中获取声明
     * @param token token字符串
     * @return 声明
     */
    private Claims getClaimsFromToken(String token) {
        Claims claims = null;
        try {
            // 移除token前缀（如果存在）
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring("Bearer ".length());
            }
            claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            logger.error("Error parsing token: {}", e.getMessage());
        }
        return claims;
    }

    /**
     * 验证token是否有效
     * @param token token字符串
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            logger.info("Validating token: {}", token.substring(0, Math.min(20, token.length())) + "...");
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                logger.warn("Claims is null, token validation failed");
                return false;
            }
            // 检查token是否过期
            boolean isExpired = claims.getExpiration().before(new Date());
            logger.info("Token expiration: {}", claims.getExpiration());
            logger.info("Is token expired: {}", isExpired);
            return !isExpired;
        } catch (Exception e) {
            logger.error("Token validation error: {}", e.getMessage());
            return false;
        }
    }
}
