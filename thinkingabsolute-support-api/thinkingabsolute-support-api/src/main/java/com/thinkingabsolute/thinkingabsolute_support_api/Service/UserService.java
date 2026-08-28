package com.thinkingabsolute.thinkingabsolute_support_api.Service;

import com.thinkingabsolute.thinkingabsolute_support_api.Dto.LoginRequest;
import com.thinkingabsolute.thinkingabsolute_support_api.Dto.LoginResponse;
import com.thinkingabsolute.thinkingabsolute_support_api.Dto.SignupRequest;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.PasswordResetAttempt;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.PasswordResetToken;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.Role;
import com.thinkingabsolute.thinkingabsolute_support_api.Entity.User;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.PasswordResetAttemptRepository;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.PasswordResetTokenRepository;
import com.thinkingabsolute.thinkingabsolute_support_api.Repository.UserRepository;
import com.thinkingabsolute.thinkingabsolute_support_api.Security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordResetAttemptRepository passwordResetAttemptRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public UserService(
            UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordResetAttemptRepository passwordResetAttemptRepository,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordResetAttemptRepository = passwordResetAttemptRepository;
        this.emailService = emailService;
    }


    // =========================================================
    // REGISTER USER
    // =========================================================

    public String registerUser(SignupRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return "Email already exists";
        }

        if (userRepository.existsByMobileNumber(
                request.getMobileNumber())) {

            return "Mobile number already exists";
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        user.setRole(Role.USER);
        user.setActive(true);

        userRepository.save(user);

        return "User Registered Successfully";
    }


    // =========================================================
    // LOGIN USER
    // =========================================================

    public LoginResponse loginUser(LoginRequest request) {

        authenticationManager.authenticate(

                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User Not Found")
                );

        String token =
                jwtService.generateToken(user.getEmail());

        return new LoginResponse(
                token,
                "Login Successful",
                user.getEmail(),
                user.getName(),
                user.getRole().name()
        );
    }


    // =========================================================
    // FORGOT PASSWORD
    // =========================================================

    public String forgotPassword(String email) {

        // =====================================================
        // NORMALIZE EMAIL
        // =====================================================

        email = email.trim().toLowerCase();


        // =====================================================
        // GENERIC RESPONSE
        // =====================================================

        String genericMessage =
                "If an account exists for this email, " +
                        "a password reset token has been sent.";


        // =====================================================
        // FIND USER
        // =====================================================

        Optional<User> optionalUser =
                userRepository.findByEmail(email);


        /*
         * Do not reveal whether the email exists.
         */
        if (optionalUser.isEmpty()) {

            return genericMessage;
        }

        User user = optionalUser.get();


        // =====================================================
        // RATE LIMIT SETTINGS
        // =====================================================

        final int MAX_ATTEMPTS = 3;

        final int RATE_LIMIT_MINUTES = 15;


        LocalDateTime now =
                LocalDateTime.now();

        LocalDateTime windowStart =
                now.minusMinutes(RATE_LIMIT_MINUTES);


        // =====================================================
        // COUNT PREVIOUS ATTEMPTS
        // =====================================================

        long attempts =
                passwordResetAttemptRepository
                        .countByEmailAndRequestedAtAfter(
                                email,
                                windowStart
                        );


        System.out.println(
                "Password reset attempts for "
                        + email
                        + " = "
                        + attempts
        );


        // =====================================================
        // CHECK RATE LIMIT
        // =====================================================

        if (attempts >= MAX_ATTEMPTS) {

            return "Too many password reset requests. " +
                    "Please try again after 15 minutes.";
        }


        // =====================================================
        // CALCULATE REMAINING ATTEMPTS
        // =====================================================

        long remainingAttempts =
                MAX_ATTEMPTS - attempts - 1;


        // =====================================================
        // RECORD THIS ATTEMPT
        // =====================================================

        PasswordResetAttempt attempt =
                new PasswordResetAttempt(
                        email,
                        now
                );

        passwordResetAttemptRepository.save(attempt);


        // =====================================================
        // REMOVE OLD RESET TOKEN
        // =====================================================

        Optional<PasswordResetToken> oldToken =
                passwordResetTokenRepository
                        .findByUser(user);

        if (oldToken.isPresent()) {

            passwordResetTokenRepository.delete(
                    oldToken.get()
            );
        }


        // =====================================================
        // GENERATE NEW RESET TOKEN
        // =====================================================

        String resetToken =
                UUID.randomUUID().toString();


        PasswordResetToken passwordResetToken =
                new PasswordResetToken();

        passwordResetToken.setToken(
                resetToken
        );

        passwordResetToken.setUser(
                user
        );

        passwordResetToken.setCreatedAt(
                now
        );

        passwordResetToken.setExpiryTime(
                now.plusMinutes(15)
        );


        // =====================================================
        // SAVE RESET TOKEN
        // =====================================================

        passwordResetTokenRepository.save(
                passwordResetToken
        );


        // =====================================================
        // SEND EMAIL
        // =====================================================

        emailService.sendPasswordResetEmail(
                user.getEmail(),
                resetToken
        );


        // =====================================================
        // RESPONSE
        // =====================================================

        return "Password reset token has been sent to your email. "
                + remainingAttempts
                + " attempt(s) remaining.";
    }


    // =========================================================
    // RESET PASSWORD
    // =========================================================

    public String resetPassword(
            String token,
            String newPassword) {


        // =====================================================
        // VALIDATE TOKEN INPUT
        // =====================================================

        if (token == null ||
                token.trim().isEmpty()) {

            return "Invalid password reset token";
        }


        // =====================================================
        // VALIDATE PASSWORD
        // =====================================================

        if (newPassword == null ||
                newPassword.length() < 6) {

            return "Password must contain at least 6 characters";
        }


        // =====================================================
        // FIND RESET TOKEN
        // =====================================================

        Optional<PasswordResetToken> optionalToken =
                passwordResetTokenRepository
                        .findByToken(token.trim());


        if (optionalToken.isEmpty()) {

            return "Invalid password reset token";
        }


        PasswordResetToken resetToken =
                optionalToken.get();


        // =====================================================
        // CHECK TOKEN EXPIRY
        // =====================================================

        if (resetToken.getExpiryTime()
                .isBefore(LocalDateTime.now())) {

            passwordResetTokenRepository.delete(
                    resetToken
            );

            return "Password reset token has expired";
        }


        // =====================================================
        // GET USER
        // =====================================================

        User user =
                resetToken.getUser();


        if (user == null) {

            passwordResetTokenRepository.delete(
                    resetToken
            );

            return "Invalid password reset request";
        }


        // =====================================================
        // UPDATE PASSWORD
        // =====================================================

        String encryptedPassword =
                passwordEncoder.encode(
                        newPassword
                );

        user.setPassword(
                encryptedPassword
        );

        userRepository.save(user);


        // =====================================================
        // DELETE USED TOKEN
        // =====================================================

        passwordResetTokenRepository.delete(
                resetToken
        );


        // =====================================================
        // SUCCESS
        // =====================================================

        return "Password reset successful";
    }

    // =========================================================
    // GET USER PROFILE
    // =========================================================

    public User getProfile(String email) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );
    }
}

