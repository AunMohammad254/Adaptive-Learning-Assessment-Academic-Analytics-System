package com.adaptivelearning.service;

import com.adaptivelearning.exception.BusinessRuleException;
import com.adaptivelearning.exception.EntityNotFoundException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.repository.UserRepository;
import com.adaptivelearning.util.PasswordHasher;
import com.adaptivelearning.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin user account management (UC-02, FR-02, NFR-05).
 */
public class UserService {
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    public UserService(UserRepository userRepository, ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
    }

    public List<User> listAllUsers(User actor) {
        RoleGuard.requireRole(actor, Role.ADMIN);
        return userRepository.findAll();
    }

    public List<User> listStudents(User actor) {
        RoleGuard.requireRole(actor, Role.ADMIN, Role.TEACHER);
        return userRepository.findByRole(Role.STUDENT);
    }

    public List<User> listTeachers(User actor) {
        RoleGuard.requireRole(actor, Role.ADMIN);
        return userRepository.findByRole(Role.TEACHER);
    }

    public User createUser(User actor, String username, String plainPassword, String fullName, Role role) {
        RoleGuard.requireRole(actor, Role.ADMIN);

        Map<String, String> errors = new LinkedHashMap<>();
        if (ValidationUtil.isBlank(username)) {
            errors.put("username", "Username is required.");
        } else if (username.trim().length() < 3) {
            errors.put("username", "Username must be at least 3 characters.");
        }
        if (ValidationUtil.isBlank(plainPassword) || plainPassword.length() < 4) {
            errors.put("password", "Password must be at least 4 characters.");
        }
        if (ValidationUtil.isBlank(fullName)) {
            errors.put("fullName", "Full name is required.");
        }
        if (role == null) {
            errors.put("role", "Role is required.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        String cleanUsername = username.trim();
        if (userRepository.findByUsername(cleanUsername).isPresent()) {
            throw new ValidationException("username", "Username '" + cleanUsername + "' is already taken.");
        }

        User saved = userRepository.save(new User(
                null,
                cleanUsername,
                PasswordHasher.hash(plainPassword),
                fullName.trim(),
                role,
                true
        ));
        activityLogService.record(actor, "CREATE_USER", "Created " + role + " account: " + cleanUsername);
        return saved;
    }

    public User updateUser(User actor, Long userId, String fullName, Role role, String newPlainPassword) {
        RoleGuard.requireRole(actor, Role.ADMIN);
        User existing = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User #" + userId + " was not found."));

        Map<String, String> errors = new LinkedHashMap<>();
        if (ValidationUtil.isBlank(fullName)) {
            errors.put("fullName", "Full name is required.");
        }
        if (role == null) {
            errors.put("role", "Role is required.");
        }
        if (newPlainPassword != null && !newPlainPassword.isBlank() && newPlainPassword.length() < 4) {
            errors.put("password", "New password must be at least 4 characters.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        existing.setFullName(fullName.trim());
        existing.setRole(role);
        if (newPlainPassword != null && !newPlainPassword.isBlank()) {
            existing.setPasswordHash(PasswordHasher.hash(newPlainPassword));
        }

        User updated = userRepository.save(existing);
        activityLogService.record(actor, "UPDATE_USER", "Updated user: " + updated.getUsername());
        return updated;
    }

    public User changeOwnPassword(User actor, String currentPlainPassword, String newPlainPassword) {
        RoleGuard.requireRole(actor, Role.ADMIN, Role.TEACHER, Role.STUDENT);
        User existing = userRepository.findById(actor.getId())
                .orElseThrow(() -> new EntityNotFoundException("User #" + actor.getId() + " was not found."));

        Map<String, String> errors = new LinkedHashMap<>();
        if (ValidationUtil.isBlank(currentPlainPassword)
                || !PasswordHasher.verify(currentPlainPassword, existing.getPasswordHash())) {
            errors.put("currentPassword", "Current password is incorrect.");
        }
        if (ValidationUtil.isBlank(newPlainPassword) || newPlainPassword.length() < 4) {
            errors.put("newPassword", "New password must be at least 4 characters.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        existing.setPasswordHash(PasswordHasher.hash(newPlainPassword));
        User updated = userRepository.save(existing);
        activityLogService.record(updated, "CHANGE_PASSWORD", "User updated their own password");
        return updated;
    }

    public User setUserActive(User actor, Long userId, boolean active) {
        RoleGuard.requireRole(actor, Role.ADMIN);
        User existing = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User #" + userId + " was not found."));
        if (!active && existing.getId().equals(actor.getId())) {
            throw new BusinessRuleException("BR-USER", "You cannot deactivate your own admin account.");
        }

        existing.setActive(active);
        User saved = userRepository.save(existing);
        activityLogService.record(actor, active ? "ACTIVATE_USER" : "DEACTIVATE_USER",
                (active ? "Activated" : "Deactivated") + " user: " + saved.getUsername());
        return saved;
    }
}
