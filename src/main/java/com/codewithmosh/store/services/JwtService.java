package com.codewithmosh.store.services;

import com.codewithmosh.store.config.JwtConfig;
import com.codewithmosh.store.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@AllArgsConstructor
public class JwtService {
    private final JwtConfig jwtConfig;

    public Jwt generateAccessToken(User user) {
        return generateToken(user, jwtConfig.getAccessTokenExpiration());
    }

    public Jwt generateRefreshToken(User user) {
        return generateToken(user, jwtConfig.getRefreshTokenExpiration());
    }

    private Jwt generateToken(User user, int tokenExpiration) {
        Claims claims = Jwts.claims()
                .subject(user.getId().toString())
                .add("email", user.getEmail())
                .add("name", user.getName())
                .add("role", user.getRole())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000L * tokenExpiration))
                .build();

        return new Jwt(claims, jwtConfig.getSecretKey());
    }

    public Jwt parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(jwtConfig.getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return new Jwt(claims, jwtConfig.getSecretKey());
        }
        catch (JwtException e) {
            return null;    //we check in filter if null means invalid token, if valid, we check if expired
        }
    }
}
/*
    ParseToken() generate a Jwt Object from a token String received in Http request.
    We only create a Jwt object if the token is cryptographically valid, not tempered
    That’s the entire design decision.

    ❌ Tampered token → no Jwt object
    ✅ Valid token → Jwt object
    ❌ Expired → still a valid token, we create the Jwt object but not usable (we check for expiration using the Jwt method)
    This is domain modeling.
    => Creating Jwt Object only from a valid token (not tempered) even if expired, that is why Jwt has only expired check method not for validation

    HEADER . PAYLOAD . SIGNATURE
    Header → algorithm, type
    Payload → claims
    Signature → verification
*/
