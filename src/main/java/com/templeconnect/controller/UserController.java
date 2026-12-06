
package com.templeconnect.controller;

import com.templeconnect.dto.LoginRequest;
import com.templeconnect.entity.User;
import com.templeconnect.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // User Registration
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
            @RequestBody User user) {

        userService.registerUser(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Registration successful!");
    }

    // User Login - Generate JWT Token
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {

        try {
            String token = userService.login(
                    request.getEmail(),
                    request.getPassword()
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Login successful!",
                            "token", token
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                            Map.of(
                                    "message",
                                    "Invalid email or password!"
                            )
                    );
        }
    }

    // Protected User Profile
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(
            Authentication authentication) {

        User user = userService.getUserProfile(
                authentication.getName()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Profile accessed successfully!",
                        "fullName", user.getFullName(),
                        "email", user.getEmail()
                )
        );
    }

    // Update User Profile
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        String fullName = request.get("fullName");

        if (fullName == null || fullName.isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "message", "Full name is required!"
                    ));
        }

        User updatedUser = userService.updateUserProfile(
                authentication.getName(),
                fullName.trim()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Profile updated successfully!",
                        "fullName", updatedUser.getFullName(),
                        "email", updatedUser.getEmail()
                )
        );
    }


    // Change User Password
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        if (currentPassword == null || currentPassword.isBlank()
                || newPassword == null || newPassword.isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Current password and new password are required!"
                    ));
        }

        if (newPassword.length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "New password must contain at least 8 characters!"
                    ));
        }

        try {
            userService.changePassword(
                    authentication.getName(),
                    currentPassword,
                    newPassword
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Password changed successfully!"
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
