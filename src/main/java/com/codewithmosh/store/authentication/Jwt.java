package com.codewithmosh.store.authentication;

import com.codewithmosh.store.users.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import javax.crypto.SecretKey;
import java.util.Date;

/*
A claim = one piece of data in a JWT (a key–value pair about the user or the token.)
| Claim | Meaning                               |
| ----- | ------------------------------------- |
| `sub` | Subject (usually user id or username) |
| `exp` | Expiration time                       |
| `iat` | Issued at                             |
| `iss` | Issuer                                |
| `aud` | Audience                              |

Claims = the collection (group) of all claims in the payload (the whole payload)
To create a token, we need Claims + SecretKey
*/
public class Jwt {
    private final Claims claims;
    private final SecretKey secretKey;

    public Jwt(Claims claims, SecretKey secretKey) {
        this.claims = claims;
        this.secretKey = secretKey;
    }

    public boolean isExpired() {
        return claims.getExpiration().before(new Date());
    }

    public Long getId() {
        return Long.parseLong(claims.getSubject());
    }

    public String getEmail() {
        return claims.get("email", String.class);
    }

    public Role getRole() {
        return Role.valueOf(claims.get("role", String.class));
    }
    //Generate the token string which needs only the claims (payload) and the secret key
    public String toString() {
        return Jwts.builder().claims(claims).signWith(secretKey).compact(); //HEADER.PAYLOAD.SIGNATURE
    }
}


