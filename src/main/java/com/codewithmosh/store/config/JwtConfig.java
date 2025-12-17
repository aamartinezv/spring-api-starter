package com.codewithmosh.store.config;

import io.jsonwebtoken.security.Keys;
import lombok.Data;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;

@Configuration
@ConfigurationProperties(prefix = "spring.jwt") //instead of using @Value, see application.yaml, the fields will be autofilled from .yaml file
@Data
public class JwtConfig {
    private String secret;                      //Spring look at spring.jwt.secret
    private int accessTokenExpiration;          //Spring look at spring.jwt.accessTokenExpiration
    private int refreshTokenExpiration;         //Spring look at spring.jwt.refreshTokenExpiration

    public SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}
