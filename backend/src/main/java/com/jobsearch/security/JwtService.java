package com.jobsearch.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT服务类
 * 提供JWT Token的生成、验证和解析功能
 * 使用HS256算法进行签名
 *
 * @author JobSearch Team
 * @version 1.0.0
 */
@Service
public class JwtService {

    /**
     * JWT签名密钥，从配置文件读取
     */
    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    /**
     * JWT Token过期时间（毫秒）
     */
    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    /**
     * 从Token中提取用户名
     *
     * @param token JWT Token
     * @return 用户名（邮箱）
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * 从Token中提取指定的Claim
     *
     * @param token          JWT Token
     * @param claimsResolver Claim解析函数
     * @param <T>            Claim类型
     * @return 解析后的Claim值
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * 为用户生成JWT Token（无额外Claims）
     *
     * @param userDetails 用户详情
     * @return JWT Token字符串
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * 为用户生成JWT Token（包含额外Claims）
     *
     * @param extraClaims 额外的Claims信息
     * @param userDetails 用户详情
     * @return JWT Token字符串
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    /**
     * 构建JWT Token
     *
     * @param extraClaims 额外的Claims信息
     * @param userDetails 用户详情
     * @param expiration  过期时间
     * @return JWT Token字符串
     */
    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 验证Token是否有效
     *
     * @param token       JWT Token
     * @param userDetails 用户详情
     * @return Token有效返回true，否则返回false
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * 检查Token是否已过期
     *
     * @param token JWT Token
     * @return 已过期返回true，否则返回false
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * 从Token中提取过期时间
     *
     * @param token JWT Token
     * @return 过期日期
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 从Token中提取所有Claims
     *
     * @param token JWT Token
     * @return Claims对象
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 获取签名密钥
     * 将Base64编码的密钥解码为HMAC密钥
     *
     * @return Key对象
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}