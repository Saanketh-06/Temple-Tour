
package com.templeconnect.repository;

import com.templeconnect.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetOtpRepository
        extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp> findByEmailAndUsedFalse(String email);

    void deleteByEmail(String email);
}
