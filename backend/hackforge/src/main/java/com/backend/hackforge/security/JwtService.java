package com.backend.hackforge.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Jwts;
import jakarta.websocket.DecodeException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Optional;

import static io.jsonwebtoken.Claims.ISSUER;

@Service
public class JwtService {

    private final long expiration;
    private final JwtParser parser;
    private final SecretKey secretKey;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration}") long expiration) {
       this.secretKey=signingKey(secret);
       this.expiration=expiration;
       this.parser=JwtParser.parse()
               .verifyWith(secretKey)
               .requireIssuer(ISSUER)
               .build();
    }

    public String generateToken(Long userId){
        if (userId==null||userId<=0){
            throw new IllegalArgumentException("Save the user before issuing a token");
        }
        Date now=new Date();
        return Jwts.builder()
                .subject(userId.toString())
                .issuer("HackForge")
                .issuedAt(now)
                .expiration(new Date(now.getTime()+expiration))
                .signWith(secretKey,Jwts.SIG.HS256)
                .compact();
    }

    public Optional<String>validateAndExtractEmail(String token){
        try {
            Claims claims=parser.parseSignedClaims(token).getPayload();
            if (claims.getExpiration()==null){
                return Optional.empty();
            }

            String subject=claims.getSubject();
            long usrId=Long.parseLong((subject));
            if(usrId<=0||!Long.toString(usrId).equals(subject)){
                return Optional.empty();
            }
            return Optional.of(usrId);
        }
        catch (JwtException|IllegalArgumentException e){
            return Optional.empty();
        }
    }

    private static SecretKey signingKey(String secret){
        byte[] key;
        try {
            key=Decoders.BASE64.decode(secret);
        }
        catch (DecodeException|IllegalArgumentException ex){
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
