package com.npc.ecommerce.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

	@Service
	public class JwtService {

	    @Value("${jwt.secret}")
	    private String secret;

	    // 1. Get signing key 
	    private SecretKey generateKey() {

	        byte[] keyBytes = Decoders.BASE64.decode(secret);

	        return Keys.hmacShaKeyFor(keyBytes);
	    }
//	    Suppose mana backend login successful ayyaka JWT token generate chesthundhi kadha.

//	    Aa token nijanga mana backend generate chesindha, leka evaraina modify chesara ani verify cheyyadaniki secret key use chestham.

	    // 2. Generate JWT token
	    public String generateToken(String username) {

	        return Jwts.builder()
	                .subject(username)
	                .issuedAt(new Date())
	                .expiration(new Date(
	                        System.currentTimeMillis() + 30 * 60 * 1000))
	                .signWith(generateKey())
	                .compact();
	    }

	    // 3. Extract username	
	    public String extractUsername(String token) {

	        return Jwts.parser()
	                .verifyWith(generateKey())
	                .build()
	                .parseSignedClaims(token)
	                .getPayload()
	                .getSubject(); 
	    }

	    // 4. Extract expiration
	    public Date extractExpiration(String token) {

	        return Jwts.parser()
	                .verifyWith(generateKey())
	                .build()
	                .parseSignedClaims(token)
	                .getPayload()
	                .getExpiration();
	    }

	    // 5. Validate token
	    public boolean validateToken(String token, String username) {

	        try {
	            return extractUsername(token).equals(username)
	                    && extractExpiration(token).after(new Date());
	        } catch (JwtException | IllegalArgumentException e) {
	            return false;
	        }
	    }
	}



/*
 * Method										Purpose
generateKey()							Configured secret ni signing key ga convert chesthundhi
generateToken()							Username tho JWT create chesthundhi
extractUsername()						JWT nunchi username retrieve chesthundhi
extractExpiration()						Token expiry date retrieve chesthundhi
validateToken()							Signature, username and expiry verify chesthundhi*/
