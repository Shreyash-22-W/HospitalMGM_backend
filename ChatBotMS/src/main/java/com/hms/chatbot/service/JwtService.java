package com.hms.chatbot.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private static final String SECRET =
            "ccc8ebd652ecbac0269dcb8590f533ace119bc3188e44ea260f7598d98f42e061665dc96cdca5c094f441c95609bb49e1e21e29ea7839375e288587f6fef6acc";

    public Claims extractClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(SECRET)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Long extractProfileId(String token) {

        Object profileId =
                extractClaims(token).get("profileId");

        if (profileId == null) {
            throw new RuntimeException(
                    "profileId not found in JWT"
            );
        }

        return ((Number) profileId).longValue();
    }

    public String extractRole(String token) {

        Object role =
                extractClaims(token).get("role");

        return role != null ? role.toString() : null;
    }

    public String extractEmail(String token) {

        Object email =
                extractClaims(token).get("email");

        return email != null ? email.toString() : null;
    }
}