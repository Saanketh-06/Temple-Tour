
package com.templeconnect.controller;

import com.templeconnect.dto.RegisterRequest;
import com.templeconnect.dto.VerifyOtpRequest;
import com.templeconnect.dto.ResendOtpRequest;
import com.templeconnect.entity.User;
import com.templeconnect.service.OtpService;
import com.templeconnect.service.EmailService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final OtpService otpService;
    private final EmailService emailService;

    public AuthController(
            OtpService otpService,
            EmailService emailService) {

        this.otpService = otpService;
        this.emailService = emailService;
    }

    // Step 1: Start registration and send OTP
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request) {

        try {
            if (request.getFullName() == null ||
                    request.getFullName().isBlank() ||
                    request.getEmail() == null ||
                    request.getEmail().isBlank() ||
                    request.getPassword() == null ||
                    request.getPassword().length() < 8) {

                return ResponseEntity.badRequest().body(
                        Map.of("message",
                                "Name, valid email and password of at least 8 characters are required.")
                );
            }

            otpService.sendRegistrationOtp(
                    request.getFullName(),
                    request.getEmail(),
                    request.getPassword()
            );

            return ResponseEntity.ok(
                    Map.of("message",
                            "Verification OTP sent to your email.")
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Step 2: Verify OTP and complete registration
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(
            @RequestBody VerifyOtpRequest request) {

        try {
            if (request.getEmail() == null ||
                    request.getOtp() == null ||
                    !request.getOtp().matches("\\d{6}")) {

                return ResponseEntity.badRequest().body(
                        Map.of("message",
                                "Valid email and six-digit OTP are required.")
                );
            }

            User user = otpService.completeRegistration(
                    request.getEmail(),
                    request.getOtp()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "message", "Email verified. Registration successful!",
                            "fullName", user.getFullName(),
                            "email", user.getEmail()
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    
@PostMapping("/resend-otp")
public ResponseEntity<?> resendOtp(
        @RequestBody ResendOtpRequest request) {

    try {

        if (request.getEmail() == null ||
                request.getEmail().isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", "Email is required.")
            );
        }

        otpService.resendRegistrationOtp(
                request.getEmail()
        );

        return ResponseEntity.ok(
                Map.of("message", "A new OTP has been sent.")
        );

    } catch (IllegalArgumentException e) {

        return ResponseEntity.badRequest().body(
                Map.of("message", e.getMessage())
        );

    } catch (IllegalStateException e) {

        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Map.of("message", e.getMessage()));
    }
}
}
