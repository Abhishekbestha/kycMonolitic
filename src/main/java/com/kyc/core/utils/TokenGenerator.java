package com.kyc.core.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;

import java.security.Key;
import java.util.Date;

public class TokenGenerator {

    @Getter
    private static final Key secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
//    private static final long EXPIRATION_TIME = 86400000; // 1 day in milliseconds
    private static final long EXPIRATION_TIME = 1800000; // 30 mins in milliseconds
    private static final long EXPIRATION_TIME_WEB = 1200000; // 20 mins in milliseconds

    public static String createWebJwt(String subject) {
        return createJWT(subject, EXPIRATION_TIME_WEB);
    }

    public static String createApiJwt(String subject) {
        return createJWT(subject, EXPIRATION_TIME);
    }

    public static String createJWT(String subject, long expiryTime) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);

        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public static boolean validateJWT(String jwt) {
        try {
            Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(jwt);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}