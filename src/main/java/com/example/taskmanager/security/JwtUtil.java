package com.example.taskmanager.security;
import com.example.taskmanager.enums.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey="my-very-secure-secret-key-which-is-atleast-32-bytes";

    private Key getSigningKey(){
      return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    public String generateToken(String email){
        return Jwts.builder()
                .subject(email)
                .claim("role","USER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+1000*60*60))
                .signWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
                .compact();
    }

    public String extractEmail(String token){
        return Jwts.parser()
                .setSigningKey(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public Role extractRole(String token){
        return Role.valueOf(
                Jwts.parser().setSigningKey(getSigningKey()).build()
                        .parseSignedClaims(token)
                        .getPayload()
                        .get("role")
                        .toString()
                );
    }
}
