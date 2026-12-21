package com.adaptivelearning.service;

import com.adaptivelearning.exception.AuthenticationException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.User;
import com.adaptivelearning.repository.UserRepository;
import com.adaptivelearning.util.PasswordHasher;
import com.adaptivelearning.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles login authentication against hashed passwords and active status (UC-01, FR-01, FR-02, NFR-05).
 */
public class AuthService {
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    public AuthService(UserRepository userRepository, ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
    }

    public User login(String username, String plainPassword) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ValidationUtil.isBlank(username)) {
            errors.put("username", "Username is required.");
        }
        if (ValidationUtil.isBlank(plainPassword)) {
            errors.put("password", "Password is required.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new AuthenticationException("Invalid username or password."));

        if (!user.isActive()) {
            throw new AuthenticationException("This account has been deactivated. Contact an administrator.");
        }

        if (!PasswordHasher.verify(plainPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password.");
        }

        activityLogService.record(user, "LOGIN", "User signed in (" + user.getRole() + ")");
        return user;
    }
}
