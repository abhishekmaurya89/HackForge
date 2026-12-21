package com.backend.hackforge.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {
    private final SecretKey secretKey;

    private final long expiration;

    public JwtService(@Value("${jwt.secret}") String secretKey,
                      @Value("${jwt.expiration}") long expiration) {
        byte[] decodedKey;
        try {
            decodedKey = Decoders.BASE64.decode(secretKey);
        } catch (IllegalArgumentException e) {
            decodedKey = secretKey.getBytes(StandardCharsets.UTF_8);
        }
        if (decodedKey.length < 32) {
            try {
                decodedKey = MessageDigest.getInstance("SHA-256")
                        .digest(secretKey.getBytes(StandardCharsets.UTF_8));
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 is not available", e);
            }
        }
        this.secretKey = Keys.hmacShaKeyFor(decodedKey);
        this.expiration = expiration;
    }

    public String generateToken(String email){
        Date now=new Date();
        return Jwts.builder()
                .subject(email)
                .issuer("HackForge")
                .issuedAt(now)
                .expiration(new Date(now.getTime()+expiration))
                .signWith(secretKey,Jwts.SIG.HS256)
                .compact();
    }

    public Optional<String>validateAndExtractEmail(String token){
        try {
            Claims claims=Jwts.parser()
                    .verifyWith(secretKey)
                    .requireIssuer("HackForge")
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (claims.getExpiration()==null){
                return Optional.empty();
            }
            return Optional.ofNullable(claims.getSubject())
                    .filter(email -> !email.isBlank());
        }
        catch (JwtException|IllegalArgumentException e){
            return Optional.empty();
        }
    }

}
