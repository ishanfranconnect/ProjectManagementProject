package com.project.config;

import java.sql.Date;
import java.util.Collections;

import javax.crypto.SecretKey;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JwtProvider {
        static SecretKey key=Keys.hmacShaKeyFor(JwtConstant.SECRETE_KEY.getBytes());
   

    public static String generateToken(Authentication auth){
       return Jwts.builder().setIssuedAt(new java.util.Date())
                   .setExpiration(new Date(new java.util.Date().getTime()+86400000))
                   .claim("email", auth.getName())
                   .signWith(key)
                   .compact();
    }

    public static String getEmailFromToken(String jwt){
        Claims claims=Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
        String email=String.valueOf(claims.get("email"));
        return email;
    }
}
