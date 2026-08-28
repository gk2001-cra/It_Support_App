package com.thinkingabsolute.thinkingabsolute_support_api.Entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_attempts")
public class PasswordResetAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private LocalDateTime requestedAt;

    public PasswordResetAttempt() {
    }

    public PasswordResetAttempt(
            String email,
            LocalDateTime requestedAt) {

        this.email = email;
        this.requestedAt = requestedAt;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }
}