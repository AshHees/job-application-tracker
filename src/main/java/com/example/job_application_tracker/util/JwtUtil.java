package com.example.job_application_tracker.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;

public class JwtUtil {

    private static final String SECRET = System.getenv().getOrDefault("JWT_SECRET", "change-this-secret-key");
    private static final long EXPIRE_MS = 24 * 60 * 60 * 1000L;

    public static String createToken(Number userId, String username) {
        return JWT.create()
                .withClaim("userId", userId.longValue())
                .withClaim("username", username)
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRE_MS))
                .sign(Algorithm.HMAC256(SECRET));
    }

    public static Long getUserId(String token) {
        DecodedJWT jwt = JWT.require(Algorithm.HMAC256(SECRET)).build().verify(token);
        return jwt.getClaim("userId").asLong();
    }
}
