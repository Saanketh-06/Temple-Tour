
package com.templeconnect.controller;

import com.templeconnect.service.PasswordResetService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/password")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(
            PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot")
    public String forgotPassword(@RequestParam String email) {

        passwordResetService.generateAndSendOtp(email);

        return "OTP sent successfully!";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(
            @RequestParam String email,
            @RequestParam String otp) {

        boolean verified =
                passwordResetService.verifyOtp(email, otp);

        if (verified) {
            return "OTP verified successfully!";
        }

        return "Invalid or expired OTP.";
    }

    @PostMapping("/reset")
    public String resetPassword(
            @RequestParam String email,
            @RequestParam String otp,
            @RequestParam String newPassword) {

        if (newPassword == null || newPassword.length() < 8) {
            return "Password must contain at least 8 characters.";
        }

        boolean reset =
                passwordResetService.resetPassword(
                        email, otp, newPassword);

        if (reset) {
            return "Password reset successfully!";
        }

        return "Invalid or expired OTP. Please request a new OTP.";
    }
}
