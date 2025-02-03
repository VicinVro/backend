package io.backend.demo.utils.jwt;

import javax.crypto.SecretKey;

import io.backend.demo.utils.constants.SecurityConstants;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class JwtUtil {
    private static final SecretKey key =Keys.hmacShaKeyFor(SecurityConstants.JWT_KEY.getBytes(StandardCharsets.UTF_8));
    public static String generateToken(UUID uuid){
        return Jwts.builder()
                .issuer("Social Media")
                .subject(uuid.toString())
                .claim("username",uuid)
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime()+ TimeUnit.DAYS.toMillis(3650)))
                .signWith(key)
                .compact();
    }
}
