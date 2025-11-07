package com.example.contact_management_system.controller;

import com.example.contact_management_system.model.dto.ApiResponse;
import com.example.contact_management_system.model.dto.authDto.*;
import com.example.contact_management_system.model.dto.contactDto.*;
import com.example.contact_management_system.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserDTO>> getCurrentUserProfile() {
        logger.info("Get current user profile request received");
        UserDTO userDTO = userService.getCurrentUserProfile();
        return ResponseEntity.ok(ApiResponse.success("Profile fetched successfully", userDTO));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        logger.info("Change password request received");
        userService.changePassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }
}