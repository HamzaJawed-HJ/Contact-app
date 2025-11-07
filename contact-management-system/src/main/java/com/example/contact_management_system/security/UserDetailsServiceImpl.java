package com.example.contact_management_system.security;


import com.example.contact_management_system.model.entity.User;
import com.example.contact_management_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.debug("Loading user by username: {}", username);

        User user = userRepository.findByEmailOrPhoneNumber(username)
                .orElseThrow(() -> {
                    logger.error("User not found with identifier: {}", username);
                    return new UsernameNotFoundException("User not found with identifier: " + username);
                });

        if (!user.getIsActive()) {
            logger.error("User account is not active: {}", username);
            throw new UsernameNotFoundException("User account is not active");
        }

        logger.debug("User loaded successfully: {}", username);
        return new org.springframework.security.core.userdetails.User(
                user.getEmail() != null ? user.getEmail() : user.getPhoneNumber(),
                user.getPassword(),
                new ArrayList<>()
        );
    }
}