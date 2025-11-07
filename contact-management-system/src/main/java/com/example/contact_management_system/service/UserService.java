package com.example.contact_management_system.service;


import com.example.contact_management_system.exception.BadRequestException;
import com.example.contact_management_system.exception.ResourceNotFoundException;
import com.example.contact_management_system.model.dto.authDto.*;

import com.example.contact_management_system.model.entity.User;
import com.example.contact_management_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RefreshTokenService refreshTokenService;

    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.debug("Getting current user: {}", username);

        return userRepository.findByEmailOrPhoneNumber(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public UserDTO getCurrentUserProfile() {
        User user = getCurrentUser();
        logger.info("Fetching profile for user: {}", user.getId());

        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = getCurrentUser();
        logger.info("Changing password for user: {}", user.getId());

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            logger.warn("Invalid current password for user: {}", user.getId());
            throw new BadRequestException("Current password is incorrect");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all refresh tokens
        refreshTokenService.revokeUserTokens(user.getId());

        logger.info("Password changed successfully for user: {}", user.getId());
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}