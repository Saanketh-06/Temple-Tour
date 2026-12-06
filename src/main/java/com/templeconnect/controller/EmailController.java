
package com.templeconnect.controller;

import com.templeconnect.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(
            @RequestBody EmailRequest request) {

        try {
            emailService.sendOtpEmail(
                    request.toEmail(),
                    request.otp()
            );

            return ResponseEntity.ok(
                    "OTP email sent successfully!"
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to send OTP email.");
        }
    }

    public record EmailRequest(
            String toEmail,
            String otp
    ) {}
}
