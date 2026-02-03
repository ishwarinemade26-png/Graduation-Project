package com.hms.user.jwt;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {
    private static final Long JWT_TOKEN_VALIDITY = 5*60*60L;

    private static final String SECRET = "b927d802e3ee0228020aad8fc941edd1599b31a576eed8833413dc798199bbeb966251444b3e5e6b81b48aa1fc829e31118ed1c4771d24eb0525c5aa54aa1d46";
    
    public String generateToken(UserDetails userDetails){
        Map<String, Object> claims = new HashMap<>();
        CustomUserDetails user=(CustomUserDetails) userDetails;
                claims.put("id", user.getId());
                claims.put("email", user.getEmail());
                claims.put("role", user.getRole());
                claims.put("name", user.getName());
                claims.put("profileId", user.getProfileId());
                return doGenerateToken(claims, user.getUsername());
    }
    public String doGenerateToken(Map<String, Object> claims, String subject){
        return Jwts.builder().setClaims(claims).setSubject(subject).setIssuedAt(new Date(System.currentTimeMillis())).setExpiration(new Date(System.currentTimeMillis()+JWT_TOKEN_VALIDITY*1000)).signWith(SignatureAlgorithm.HS512, SECRET).compact();
    }

}