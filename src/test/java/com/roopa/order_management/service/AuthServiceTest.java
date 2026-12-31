package com.roopa.order_management.service;

import com.roopa.order_management.dto.AuthResponse;
import com.roopa.order_management.dto.LoginRequest;
import com.roopa.order_management.dto.RegisterRequest;
import com.roopa.order_management.entity.User;
import com.roopa.order_management.repository.UserRepository;
import com.roopa.order_management.security.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;


    // TEST 1: Successful registration

    @Test
    void registerSuccessfully() {

        RegisterRequest request =
                new RegisterRequest("roopa", "password123");

        when(userRepository.existsByName("roopa"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(jwtService.generateToken("roopa"))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals("test-jwt-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("roopa", response.username());

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        assertEquals("roopa", captor.getValue().getName());
        assertEquals("encodedPassword", captor.getValue().getPassword());
    }


    // TEST 2: Duplicate username

    @Test
    void registerFailsWhenUsernameAlreadyExists() {

        RegisterRequest request =
                new RegisterRequest("roopa", "password123");

        when(userRepository.existsByName("roopa"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        assertEquals(409, exception.getStatusCode().value());

        verify(userRepository, never()).save(any(User.class));
    }


    // TEST 3: Successful login

    @Test
    void loginSuccessfully() {

        User user = new User();
        user.setName("roopa");
        user.setPassword("encodedPassword");

        LoginRequest request =
                new LoginRequest("roopa", "password123");

        when(userRepository.findByName("roopa"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("roopa"))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("test-jwt-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("roopa", response.username());
    }


    // TEST 4: Incorrect password

    @Test
    void loginFailsWithIncorrectPassword() {

        User user = new User();
        user.setName("roopa");
        user.setPassword("encodedPassword");

        LoginRequest request =
                new LoginRequest("roopa", "wrongPassword");

        when(userRepository.findByName("roopa"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword", "encodedPassword"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request)
        );

        assertEquals(401, exception.getStatusCode().value());

        verify(jwtService, never()).generateToken(anyString());
    }
}
