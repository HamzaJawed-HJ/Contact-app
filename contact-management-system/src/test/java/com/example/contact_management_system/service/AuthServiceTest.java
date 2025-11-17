package com.example.contact_management_system.service;


import com.example.contact_management_system.exception.DuplicateResourceException;
import com.example.contact_management_system.exception.UnauthorizedException;
import com.example.contact_management_system.model.dto.*;
import com.example.contact_management_system.model.dto.authDto.AuthResponse;
import com.example.contact_management_system.model.dto.authDto.LoginRequest;
import com.example.contact_management_system.model.dto.authDto.RegisterRequest;
import com.example.contact_management_system.model.entity.RefreshToken;
import com.example.contact_management_system.model.entity.User;
import com.example.contact_management_system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;
    private RefreshToken refreshToken;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .emailOrPhone("sarwar@gmail.com")
                .password("123456789")
                .firstName("sarwar")
                .lastName("sammad")
                .build();

        loginRequest = LoginRequest.builder()
                .emailOrPhone("sarwar@gmail.com")
                .password("123456789")
                .build();

        user = User.builder()
                .id(1L)
                .email("sarwar@gmail.com")
                .password("123456789")
                .firstName("sarwar")
                .lastName("sammad")
                .isActive(true)
                .build();

        refreshToken = RefreshToken.builder()
                .id(1L)
                .token("refresh-token")
                .user(user)
                .expiryDate(LocalDateTime.now().plusDays(7))
                .createdAt(LocalDateTime.now())
                .isRevoked(false)
                .build();
    }

    @Test
    void register_Success() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(mock(UserDetails.class));
        when(jwtService.generateAccessToken(any(UserDetails.class))).thenReturn("access-token");
        when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn(refreshToken);
        when(jwtService.getAccessTokenExpiration()).thenReturn(86400000L);

        // When
        AuthResponse response = authService.register(registerRequest);

        // Then
        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertNotNull(response.getUser());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_DuplicateEmail_ThrowsException() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        assertThrows(DuplicateResourceException.class, () -> {
            authService.register(registerRequest);
        });
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_Success() {
        // Given
        when(userRepository.findByEmailOrPhoneNumber(anyString())).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(mock(UserDetails.class));
        when(jwtService.generateAccessToken(any(UserDetails.class))).thenReturn("access-token");
        when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn(refreshToken);
        when(jwtService.getAccessTokenExpiration()).thenReturn(86400000L);

        // When
        AuthResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_InvalidCredentials_ThrowsException() {
        // Given
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new UnauthorizedException("Invalid credentials"));

        // When & Then
        assertThrows(UnauthorizedException.class, () -> {
            authService.login(loginRequest);
        });
    }

    @Test
    void login_InactiveUser_ThrowsException() {
        // Given
        user.setIsActive(false);
        when(userRepository.findByEmailOrPhoneNumber(anyString())).thenReturn(Optional.of(user));

        // When & Then
        assertThrows(UnauthorizedException.class, () -> {
            authService.login(loginRequest);
        });
    }

    @Test
    void logout_Success() {
        // Given
        String token = "refresh-token";

        // When
        authService.logout(token);

        // Then
        verify(refreshTokenService, times(1)).revokeToken(token);
    }
}