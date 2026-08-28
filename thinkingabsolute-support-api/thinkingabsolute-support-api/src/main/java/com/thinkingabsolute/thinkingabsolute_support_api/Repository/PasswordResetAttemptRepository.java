package com.thinkingabsolute.thinkingabsolute_support_api.Repository;

import com.thinkingabsolute.thinkingabsolute_support_api.Entity.PasswordResetAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface PasswordResetAttemptRepository
        extends JpaRepository<PasswordResetAttempt, Long> {

    long countByEmailAndRequestedAtAfter(
            String email,
            LocalDateTime time);
}