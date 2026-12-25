package com.jobtracker.backend.security;

import com.jobtracker.backend.user.User;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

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
