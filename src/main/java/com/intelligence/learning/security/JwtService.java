package com.intelligence.learning.security;


import com.intelligence.learning.entity.UserEntity;
import com.intelligence.learning.model.dto.UserDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class JwtService {


    private final SecretKey secretKey;
    private final long accessTokenExpireTime;
    private final long refreshTokenExpireTime;
    private final String issuer;


    public JwtService(
            @Value("${security.jwt.secret}") String secretKey,
            @Value("${security.jwt.access-token-expire-time}") long accessTokenExpireTime,
            @Value("${security.jwt.refresh-token-expire-time}") long refreshTokenExpireTime,
            @Value("${security.jwt.issuer}") String issuer) {

        this.accessTokenExpireTime = accessTokenExpireTime;
        this.refreshTokenExpireTime = refreshTokenExpireTime;
        this.issuer = issuer;
        this.secretKey = Keys.hmacShaKeyFor(secretKey.getBytes());
    }


    // generate jwt access token

    public String generateAccessToken(UserEntity user){
        Instant now = Instant.now();
        List<String> roles = (user.getRole() == null ) ?
                List.of() : List.of(user.getRole().name());


        return Jwts
                .builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getUserId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .claims(Map.of(
                        "name",user.getName(),
                        "email",user.getEmailId(),
                        "ty","access"
                ))
                .expiration(Date.from(now.plusMillis(accessTokenExpireTime)))
                .signWith(secretKey)
                .compact();
    }

    // generate jwt refresh token
    public String generateRefreshToken(UserEntity user){

        Instant now = Instant.now();
        List<String> roles = (user.getRole() == null ) ?
                List.of() : List.of(user.getRole().name());

        return Jwts
                .builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getUserId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .claims(Map.of(
                        "ty","refresh"
                ))
                .expiration(Date.from(now.plusMillis(refreshTokenExpireTime)))
//                .signWith(secretKey)
                .compact();

    }

    // check isAccessToken is AccessToken or not
    public boolean isAccessToken(String token){



        return true;
    }

    // check isToken is refreshToken or not
    public boolean isRefreshToken(String token){
        return true;
    }

    public Jws<Claims> parseAccessToken(String token){
        return Jwts
                .parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token);
    }

    public Claims getPayload(String token){
        return this.parseAccessToken(token).getPayload();
    }



}
