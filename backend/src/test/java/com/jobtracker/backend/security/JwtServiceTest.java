package com.jobtracker.backend.security;

import com.jobtracker.backend.user.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.io.Encoders;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    // A fresh random key for each test run, so no secret is stored in the repo
    private final JwtService jwtService = new JwtService(
            Encoders.BASE64.encode(Jwts.SIG.HS256.key().build().getEncoded()));

    private final User alice = new User("alice@example.com", "encoded-password", "Alice", "Smith");
    private final User bob = new User("bob@example.com", "encoded-password", "Bob", "Jones");

    @Test
    void generatedTokenContainsTheUsername() {
        String token = jwtService.generateToken(alice);

        assertEquals("alice@example.com", jwtService.extractUsername(token));
    }

    @Test
    void tokenIsValidForTheUserItWasIssuedTo() {
        String token = jwtService.generateToken(alice);

        assertTrue(jwtService.isTokenValid(token, alice));
    }

    @Test
    void tokenIsRejectedForAnotherUser() {
        String token = jwtService.generateToken(alice);

        assertFalse(jwtService.isTokenValid(token, bob));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtService.generateToken(alice);
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "B" : "A");

        assertThrows(JwtException.class, () -> jwtService.extractUsername(tampered));
    }
}
