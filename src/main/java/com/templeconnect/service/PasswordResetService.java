
package com.templeconnect.service;

import com.templeconnect.entity.PasswordResetOtp;
import com.templeconnect.entity.User;
import com.templeconnect.repository.PasswordResetOtpRepository;
import com.templeconnect.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class PasswordResetService {

    private final PasswordResetOtpRepository otpRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            PasswordResetOtpRepository otpRepository,
            UserRepository userRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {

        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void generateAndSendOtp(String email) {

        String otp = String.format("%06d",
                secureRandom.nextInt(1000000));

        String otpHash = passwordEncoder.encode(otp);

        otpRepository.deleteByEmail(email);

        PasswordResetOtp resetOtp = new PasswordResetOtp(
                email,
                otpHash,
                LocalDateTime.now().plusMinutes(5)
        );

        otpRepository.save(resetOtp);

        emailService.sendOtpEmail(email, otp);
    }

    @Transactional
    public boolean verifyOtp(String email, String otp) {

        var resetOtpOptional =
                otpRepository.findByEmailAndUsedFalse(email);

        if (resetOtpOptional.isEmpty()) {
            return false;
        }

        var resetOtp = resetOtpOptional.get();

        if (resetOtp.getExpiryTime()
                .isBefore(LocalDateTime.now())) {

            otpRepository.deleteByEmail(email);
            return false;
        }

        if (resetOtp.getAttempts() >= 5) {
            otpRepository.deleteByEmail(email);
            return false;
        }

        resetOtp.setAttempts(resetOtp.getAttempts() + 1);
        otpRepository.save(resetOtp);

        if (!passwordEncoder.matches(
                otp, resetOtp.getOtpHash())) {

            if (resetOtp.getAttempts() >= 5) {
                otpRepository.deleteByEmail(email);
            }

            return false;
        }

        resetOtp.setUsed(true);
        otpRepository.save(resetOtp);

        return true;
    }

    @Transactional
    public boolean resetPassword(
            String email,
            String otp,
            String newPassword) {

        var resetOtpOptional =
                otpRepository.findByEmailAndUsedFalse(email);

        if (resetOtpOptional.isEmpty()) {
            return false;
        }

        PasswordResetOtp resetOtp =
                resetOtpOptional.get();

        // Check OTP expiry
        if (resetOtp.getExpiryTime()
                .isBefore(LocalDateTime.now())) {

            otpRepository.deleteByEmail(email);
            return false;
        }

        // Check maximum attempts
        if (resetOtp.getAttempts() >= 5) {
            otpRepository.deleteByEmail(email);
            return false;
        }

        // Count this verification attempt
        resetOtp.setAttempts(resetOtp.getAttempts() + 1);
        otpRepository.save(resetOtp);

        // Verify OTP
        if (!passwordEncoder.matches(
                otp, resetOtp.getOtpHash())) {

            if (resetOtp.getAttempts() >= 5) {
                otpRepository.deleteByEmail(email);
            }

            return false;
        }

        // Find user
        var userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            return false;
        }

        User user = userOptional.get();

        // Hash the new password
        user.setPasswordHash(
                passwordEncoder.encode(newPassword));

        // Save updated password
        userRepository.save(user);

        // Mark OTP as used
        resetOtp.setUsed(true);
        otpRepository.save(resetOtp);

        return true;
    }
}
