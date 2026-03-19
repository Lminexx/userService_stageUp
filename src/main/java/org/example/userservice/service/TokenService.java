package org.example.userservice.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.example.userservice.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class TokenService {

    @Value("${spring.jwt.secret}")
    private String secretKey;

    @Value("${spring.jwt.lifetime}")
    private String lifetime;

    private UserService userService;

    public TokenService(UserService userService) {
        this.userService = userService;
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(User user) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + Long.parseLong(lifetime));

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("username", user.getUsername());
        claims.put("exp", expirationDate);
        claims.put("role", user.getRole());
        return Jwts.builder()
                .claim("id", user.getId())
                .claim("username", user.getUsername())
                .claim("role", user.getRole())
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey())
                .compact();
    }

    public Claims parseToken(String token) {
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return jws.getBody();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void checkToken(String token) {
        Claims claims = parseToken(token);
        Long id = claims.get("id", Long.class);
        String username = claims.get("username", String.class);
        Date expiration = claims.getExpiration();

        if (expiration.before(new Date())) {
            throw new RuntimeException("Token expired");
        }

        User user = userService.getUserById(id);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        if (!user.getUsername().equals(username)) {
            throw new RuntimeException("Token invalid");
        }
    }
}