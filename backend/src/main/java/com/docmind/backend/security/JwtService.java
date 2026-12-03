package com.docmind.backend.security;

import com.docmind.backend.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
	private final SecretKey key;
	private final long expirationSeconds;

	public JwtService(@Value("${JWT_SECRET}") String secret,
			@Value("${JWT_EXPIRATION_SECONDS:3600}") long expirationSeconds) {
		if (secret.getBytes(StandardCharsets.UTF_8).length < 32 || expirationSeconds < 1) {
			throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes and expiration positive");
		}
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationSeconds = expirationSeconds;
	}

	public String issue(User user) {
		Instant now = Instant.now();
		return Jwts.builder().subject(user.getUsername()).claim("role", user.getRole().name())
				.issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(expirationSeconds)))
				.signWith(key).compact();
	}

	public String validateAndGetSubject(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
	}
}
