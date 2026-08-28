package com.thinkingabsolute.thinkingabsolute_support_api.Service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(
            String email,
            String token) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);

        message.setSubject(
                "ThinkingAbsolute - Password Reset"
        );

        message.setText(
                "Hello,\n\n"
                        + "We received a request to reset your password.\n\n"

                        + "Your password reset token is:\n\n"
                        + token
                        + "\n\n"

                        + "This token will expire in 15 minutes.\n\n"

                        + "Use this token in the ThinkingAbsolute app "
                        + "to reset your password.\n\n"

                        + "If you did not request this password reset, "
                        + "please ignore this email.\n\n"

                        + "Regards,\n"
                        + "ThinkingAbsolute IT Support"
        );

        mailSender.send(message);

        System.out.println(
                "Password reset email sent to: " + email
        );
    }
}

