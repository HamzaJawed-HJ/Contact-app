package com.example.contact_management_system.service;


import com.example.contact_management_system.exception.DuplicateResourceException;
import com.example.contact_management_system.exception.UnauthorizedException;
import com.example.contact_management_system.model.dto.*;
import com.example.contact_management_system.model.dto.authDto.*;
import com.example.contact_management_system.model.entity.RefreshToken;
import com.example.contact_management_system.model.entity.User;
import com.example.contact_management_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        logger.info("Registering new user");

        String emailOrPhone = request.getEmailOrPhone().trim();
        boolean isEmail = isEmail(emailOrPhone);

        // Check if user already exists
        if (isEmail) {
            if (userRepository.existsByEmail(emailOrPhone)) {
                logger.warn("Email already registered: {}", emailOrPhone);
                throw new DuplicateResourceException("Email is already registered");
            }
        } else {
            if (userRepository.existsByPhoneNumber(emailOrPhone)) {
                logger.warn("Phone number already registered: {}", emailOrPhone);
                throw new DuplicateResourceException("Phone number is already registered");
            }
        }

        // Create user
        User user = User.builder()
                .email(isEmail ? emailOrPhone : null)
                .phoneNumber(isEmail ? null : emailOrPhone)
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .isActive(true)
                .build();

        user = userRepository.save(user);
        logger.info("User registered successfully with ID: {}", user.getId());

        // Generate tokens
        UserDetails userDetails = userDetailsService.loadUserByUsername(emailOrPhone);
        String accessToken = jwtService.generateAccessToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return buildAuthResponse(user, accessToken, refreshToken.getToken());
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        logger.info("User login attempt");

        String emailOrPhone = request.getEmailOrPhone().trim();

        // Authenticate
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(emailOrPhone, request.getPassword())
        );

        // Get user
        User user = userRepository.findByEmailOrPhoneNumber(emailOrPhone)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!user.getIsActive()) {
            logger.warn("Inactive user login attempt: {}", emailOrPhone);
            throw new UnauthorizedException("User account is not active");
        }

        // Generate tokens
        UserDetails userDetails = userDetailsService.loadUserByUsername(emailOrPhone);
        String accessToken = jwtService.generateAccessToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        logger.info("User logged in successfully: {}", user.getId());
        return buildAuthResponse(user, accessToken, refreshToken.getToken());
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        logger.info("Refreshing access token");

        String requestRefreshToken = request.getRefreshToken();

        RefreshToken refreshToken = refreshTokenService.findByToken(requestRefreshToken)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        refreshToken = refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();
        UserDetails userDetails = userDetailsService.loadUserByUsername(
                user.getEmail() != null ? user.getEmail() : user.getPhoneNumber()
        );

        String accessToken = jwtService.generateAccessToken(userDetails);

        logger.info("Access token refreshed for user: {}", user.getId());
        return buildAuthResponse(user, accessToken, requestRefreshToken);
    }

    @Transactional
    public void logout(String refreshToken) {
        logger.info("User logout");
        refreshTokenService.revokeToken(refreshToken);
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        UserDTO userDTO = UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration())
                .user(userDTO)
                .build();
    }

    private boolean isEmail(String input) {
        return EMAIL_PATTERN.matcher(input).matches();
    }
}