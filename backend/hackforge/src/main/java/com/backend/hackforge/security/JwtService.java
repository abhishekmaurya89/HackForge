package com.backend.hackforge.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JwtService {

    private static final String ISSUER = "HackForge";

    private final long expiration;
    private final JwtParser parser;
    private final SecretKey secretKey;
    private final ConcurrentHashMap<Long, String> activeTokenIds = new ConcurrentHashMap<>();

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration}") long expiration) {
        this.secretKey = signingKey(secret);
        this.expiration = expiration;
        this.parser = Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(ISSUER)
                .build();
    }

    public String generateToken(Long userId){
        if (userId==null||userId<=0){
            throw new IllegalArgumentException("Save the user before issuing a token");
        }
        Date now=new Date();
        String tokenId = UUID.randomUUID().toString();
        String token = Jwts.builder()
                .id(tokenId)
                .subject(userId.toString())
                .issuer(ISSUER)
                .issuedAt(now)
                .expiration(new Date(now.getTime()+expiration))
                .signWith(secretKey,Jwts.SIG.HS256)
                .compact();
        activeTokenIds.put(userId, tokenId);
        return token;
    }

    public Optional<Long> validateAndExtractUserId(String token) {
        try {
            Claims claims = parser.parseSignedClaims(token).getPayload();
            if (claims.getExpiration() == null) {
                return Optional.empty();
            }

            String subject = claims.getSubject();
            long userId = Long.parseLong(subject);
            if (userId <= 0 || !Long.toString(userId).equals(subject)) {
                return Optional.empty();
            }
            String tokenId = claims.getId();
            if (tokenId == null || !tokenId.equals(activeTokenIds.get(userId))) {
                return Optional.empty();
            }
            return Optional.of(userId);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private static SecretKey signingKey(String secret){
        byte[] key;
        try {
            key=Decoders.BASE64.decode(secret);
        }
        catch (DecodingException | IllegalArgumentException ex) {
            key=secret.getBytes(StandardCharsets.UTF_8);
        }
        if (key.length<32){
            try {
                key=MessageDigest.getInstance("SHA-256").digest(key);
            }
            catch (NoSuchAlgorithmException ex){
                throw new IllegalStateException("SHA-256 is unavailable",ex);
            }
        }
        return Keys.hmacShaKeyFor(key);
    }

}
