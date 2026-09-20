package com.tom.xmprov2.utils;

import com.tom.xmprov2.exception.CustomException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class JwtUtil {

    //@Value 把application.yml 里的值，搬进 Java 变量

    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expire}")
    private Long expire;

    //SecretKey是 JDK 自带的
    private SecretKey getKey() {
        //把你的字符串密钥，转换成 HS256 算法要求的密钥对象
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** 发令牌：把 userId 和 role 塞进 payload */
    public String generateToken(Integer userId, String role) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))   // 标准字段 sub
                .claim("role", role)               // 自定义字段
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expire))
                .signWith(getKey())
                .compact();
    }

    /** 验令牌：失败抛异常，成功返回载荷 */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new CustomException("401","登录已失效，请重新登录");
        }
    }

    public Integer getUserId(String token) {
        return Integer.valueOf(parseToken(token).getSubject());
    }

    public String getRole(String token) {
        return parseToken(token).get("role", String.class);
    }
}
