package com.example.demo.service;

import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	public String generateToken(UserDetails details) {
		return Jwts.builder().subject(details.getUsername()).issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 10))
				.signWith(generateKey(), Jwts.SIG.HS256).compact();
	}

	private SecretKey generateKey() {
		final String SECRET = "thisismysecretthisismysecretthisismysecretthisismysecretthisismysecretthisismysecret";
		byte[] byteKey = Decoders.BASE64.decode(SECRET);
		return Keys.hmacShaKeyFor(byteKey);
	}

	public String extractUsername(String token) {
		return extractClaims(token, Claims::getSubject);
	}

	private <T> T extractClaims(String token, Function<Claims, T> resolver) {
		final Claims claim = Jwts.parser().verifyWith(generateKey()).build().parseSignedClaims(token).getPayload();
		return resolver.apply(claim);
	}

	public boolean validateToken(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
	}

	private boolean isTokenExpired(String token) {
		return extractClaims(token, Claims::getExpiration).before(new Date());
	}

}
