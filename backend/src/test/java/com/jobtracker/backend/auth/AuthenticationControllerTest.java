package com.jobtracker.backend.auth;

import com.jobtracker.backend.security.JwtService;
import com.jobtracker.backend.user.User;
import com.jobtracker.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;

    private AuthenticationController controller;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        controller = new AuthenticationController(userRepository, passwordEncoder, authenticationManager, jwtService);
    }

    @Test
    void registerRejectsEmailThatIsAlreadyInUse() {
        User existing = new User("alice@example.com", "hash", "Alice", "Smith");
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(existing));

        ResponseEntity<String> response = controller.register(
                new AuthenticationController.RegisterRequest("alice@example.com", "secret", "Alice", "Smith"));

        assertEquals(400, response.getStatusCode().value());
        assertEquals("Error: Email is already in use!", response.getBody());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerSavesUserWithEncodedPassword() {
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");

        ResponseEntity<String> response = controller.register(
                new AuthenticationController.RegisterRequest("new@example.com", "secret", "New", "User"));

        assertEquals(200, response.getStatusCode().value());
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("new@example.com", captor.getValue().getEmail());
        assertEquals("encoded-secret", captor.getValue().getPassword());
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        User user = new User("alice@example.com", "hash", "Alice", "Smith");
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("token-123");

        ResponseEntity<Map<String, String>> response = controller.login(
                new AuthenticationController.LoginRequest("alice@example.com", "secret"));

        assertEquals(200, response.getStatusCode().value());
        assertEquals("token-123", response.getBody().get("token"));
    }

    @Test
    void loginFailsWhenAuthenticationFails() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> controller.login(
                new AuthenticationController.LoginRequest("alice@example.com", "wrong")));
        verify(jwtService, never()).generateToken(any());
    }
}
