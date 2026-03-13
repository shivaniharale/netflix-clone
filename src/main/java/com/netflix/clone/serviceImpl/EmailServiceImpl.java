package com.netflix.clone.serviceImpl;

import com.netflix.clone.exceptions.EmailNotVerifiedException;
import com.netflix.clone.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Value("${app.frontend.url:http://localhost:4200}")
    private String frontEndUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Autowired
    JavaMailSender mailSender;

    @Override
    public void sendVerificationEmail(String toEmail, String token) {

        try {
            SimpleMailMessage message =new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Netflix Clone - Verify Your Email");

            String verificationLink = frontEndUrl+"/verify-email?token"+token;

            String emailBody =
                    "Hi,\n\n"
                            + "Welcome to Netflix Clone! 🎬\n\n"
                            + "Please verify your email address to activate your account:\n"
                            + verificationLink + "\n\n"
                            + "If you didn’t create this account, you can ignore this email.\n\n"
                            + "Thanks,\n"
                            + "Netflix Clone Team";

            message.setText(emailBody);
            mailSender.send(message);
            logger.info("Verification email sent to {}",toEmail);
        } catch (MailException e) {
            logger.error("failed to send email to {} :",toEmail,e.getMessage(),e);
            throw new EmailNotVerifiedException("Failed to send Verification email");
        }


    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String token) {

        try {
            SimpleMailMessage message =new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Netflix Clone - Reset Your Password");

            String resetLink = frontEndUrl+"/reset-password?token"+token;

            String emailBody =
                    "Hi,\n\n"
                            + "We received a request to reset your Netflix Clone password.\n\n"
                            + "Reset your password using the link below:\n"
                            + resetLink + "\n\n"
                            + "This link will expire in 15 minutes. If you didn’t request this, ignore this email.\n\n"
                            + "Thanks,\n"
                            + "Netflix Clone Team";

            message.setText(emailBody);
            mailSender.send(message);
            logger.info("Password Reset email sent to {}",toEmail);
        } catch (MailException e) {
            logger.error("failed to send email to {} :",toEmail,e.getMessage(),e);
            throw new RuntimeException("Failed to send reset password link to {}");
        }

    }
}
