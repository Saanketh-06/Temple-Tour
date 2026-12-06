
package com.templeconnect.service;

import com.templeconnect.entity.PendingRegistration;
import com.templeconnect.entity.User;

import com.templeconnect.repository.PendingRegistrationRepository;
import com.templeconnect.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class OtpService {

    private final PendingRegistrationRepository pendingRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final UserService userService;

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 5;

    // Constructor injection
    public OtpService(
            PendingRegistrationRepository pendingRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            UserService userService) {

        this.pendingRepository = pendingRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.userService = userService;
    }

    // Generate six-digit OTP
    private String generateOtp() {

        return String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );
    }

    // Generate and send registration OTP
    public void sendRegistrationOtp(
            String fullName,
            String email,
            String rawPassword) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        LocalDateTime now = LocalDateTime.now();

        PendingRegistration pending =
                pendingRepository.findByEmail(normalizedEmail)
                        .orElseGet(PendingRegistration::new);

        // Check resend cooldown
        if (pending.getId() != null
                && pending.getLastSentAt() != null
                && now.isBefore(
                    pending.getLastSentAt().plusSeconds(
                            RESEND_COOLDOWN_SECONDS
                    ))) {

            throw new IllegalStateException(
                    "Please wait 60 seconds before requesting another OTP."
            );
        }

        String otp = generateOtp();

        pending.setFullName(fullName.trim());
        pending.setEmail(normalizedEmail);

        // Hash password
        pending.setPasswordHash(
                passwordEncoder.encode(rawPassword)
        );

        // Hash OTP
        pending.setOtpHash(
                passwordEncoder.encode(otp)
        );

        pending.setExpiresAt(
                now.plusMinutes(OTP_EXPIRY_MINUTES)
        );

        pending.setLastSentAt(now);
        pending.setAttempts(0);

        pendingRepository.save(pending);

        try {

            emailService.sendOtpEmail(
                    normalizedEmail,
                    otp
            );

        } catch (Exception e) {

            pendingRepository.delete(pending);

            throw new IllegalStateException(
                    "Unable to send verification email. Please try again."
            );
        }
    }

    // Resend OTP
    public void resendRegistrationOtp(String email) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        PendingRegistration pending =
                pendingRepository.findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "No pending registration found."
                                )
                        );

        LocalDateTime now = LocalDateTime.now();

        // Check 60-second cooldown
        if (pending.getLastSentAt() != null
                && now.isBefore(
                    pending.getLastSentAt().plusSeconds(
                            RESEND_COOLDOWN_SECONDS
                    ))) {

            throw new IllegalStateException(
                    "Please wait 60 seconds before requesting another OTP."
            );
        }

        // Preserve existing OTP information
        String oldOtpHash = pending.getOtpHash();
        LocalDateTime oldExpiry = pending.getExpiresAt();
        LocalDateTime oldSentAt = pending.getLastSentAt();
        int oldAttempts = pending.getAttempts();

        // Generate new OTP
        String newOtp = generateOtp();

        pending.setOtpHash(
                passwordEncoder.encode(newOtp)
        );

        pending.setExpiresAt(
                now.plusMinutes(OTP_EXPIRY_MINUTES)
        );

        pending.setLastSentAt(now);

        // Reset attempts for the new OTP
        pending.setAttempts(0);

        pendingRepository.save(pending);

        try {

            emailService.sendOtpEmail(
                    normalizedEmail,
                    newOtp
            );

        } catch (Exception e) {

            // Restore previous OTP information
            pending.setOtpHash(oldOtpHash);
            pending.setExpiresAt(oldExpiry);
            pending.setLastSentAt(oldSentAt);
            pending.setAttempts(oldAttempts);

            pendingRepository.save(pending);

            throw new IllegalStateException(
                    "Unable to resend OTP. Please try again."
            );
        }
    }

    // Verify registration OTP
    public PendingRegistration verifyRegistrationOtp(
            String email,
            String submittedOtp) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        PendingRegistration pending =
                pendingRepository.findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "No pending registration found."
                                )
                        );

        // Check expiration
        if (!LocalDateTime.now().isBefore(
                pending.getExpiresAt())) {

            pendingRepository.delete(pending);

            throw new IllegalArgumentException(
                    "OTP has expired. Please request a new OTP."
            );
        }

        // Check maximum attempts
        if (pending.getAttempts() >= MAX_ATTEMPTS) {

            pendingRepository.delete(pending);

            throw new IllegalArgumentException(
                    "Maximum OTP attempts exceeded. Please register again."
            );
        }

        // Match submitted OTP with stored hash
        boolean validOtp = passwordEncoder.matches(
                submittedOtp,
                pending.getOtpHash()
        );

        if (!validOtp) {

            int attempts = pending.getAttempts() + 1;

            pending.setAttempts(attempts);

            if (attempts >= MAX_ATTEMPTS) {

                pendingRepository.delete(pending);

                throw new IllegalArgumentException(
                        "Maximum OTP attempts exceeded. Please register again."
                );
            }

            pendingRepository.save(pending);

            throw new IllegalArgumentException(
                    "Invalid OTP. Attempts remaining: "
                            + (MAX_ATTEMPTS - attempts)
            );
        }

        return pending;
    }

    // Complete registration after OTP verification
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public User completeRegistration(
            String email,
            String otp) {

        PendingRegistration pending =
                verifyRegistrationOtp(email, otp);

        // Save verified user
        User user = userService.completeVerifiedRegistration(
                pending.getFullName(),
                pending.getEmail(),
                pending.getPasswordHash()
        );

        // Delete temporary registration
        pendingRepository.delete(pending);

        return user;
    }
}
