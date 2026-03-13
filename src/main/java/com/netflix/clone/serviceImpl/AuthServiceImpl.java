package com.netflix.clone.serviceImpl;

import com.netflix.clone.dao.UserRepository;
import com.netflix.clone.dtos.request.LoginRequest;
import com.netflix.clone.dtos.request.UserRequest;
import com.netflix.clone.dtos.response.EmailValidationResponse;
import com.netflix.clone.dtos.response.LoginResponse;
import com.netflix.clone.dtos.response.MessageResponse;
import com.netflix.clone.entities.User;
import com.netflix.clone.enums.Role;
import com.netflix.clone.exceptions.*;
import com.netflix.clone.security.JwtUtil;
import com.netflix.clone.service.AuthService;
import com.netflix.clone.service.EmailService;
import com.netflix.clone.util.ServiceUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ServiceUtil serviceUtil;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public MessageResponse signUp(UserRequest userRequest) {
        if(userRepository.existsByEmail(userRequest.getEmail())){
            throw  new EmailAlreadyExistsException("Email already exists");
        }

        User user =new User();
        user.setEmail(userRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setFullName(userRequest.getFullName());
        user.setRole(Role.USER);
        user.setActive(true);
        user.setEmailVerified(false);
        String verificationToken = UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);
        user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
        userRepository.save(user);
        emailService.sendVerificationEmail(userRequest.getEmail(), verificationToken);

        return new MessageResponse("Registration Successful! Please check your email to verify your account");
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail()).filter(u -> passwordEncoder.matches(loginRequest.getPassword(),u.getPassword()))
                .orElseThrow(() -> new BadCredentialException(("Invalid email or password")));

        if(!user.isActive()){
            throw new AccountDeactivatedException("Your account has been deactivated please contact support for assistence");
        }

        if (!user.isEmailVerified()){
            throw new EmailNotVerifiedException("Please verify your email address before logging in. Check your inbox for verification link");
        }

        final String token = jwtUtil.generateToken(user.getEmail(),user.getRole().name());


        return new LoginResponse(token,user.getEmail(), user.getFullName(), user.getRole().name());
    }

    @Override
    public EmailValidationResponse validateEmail(String email) {
        boolean exists = userRepository.existsByEmail(email);
        return new EmailValidationResponse(exists,!exists);
    }

    @Override
    public MessageResponse verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired verification token."));

        if(user.getVerificationTokenExpiry() == null ||
                user.getVerificationTokenExpiry().isBefore(Instant.now())){
            throw new InvalidTokenException("Verification link has expired. Please request a new one.");
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);
        userRepository.save(user);

        return new MessageResponse("Email verified successfully, you can now login.");
    }

    @Override
    public MessageResponse resendVerification(String email) {
        User user = serviceUtil.getUserByEmailOrThrow(email);

        String verificationToken = UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);
        user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
        userRepository.save(user);
        emailService.sendVerificationEmail(email,verificationToken);
        return new MessageResponse("Verification email resent successfully! Please check your inbox.");
    }

    @Override
    public MessageResponse forgotPassword(String email) {
        User user = serviceUtil.getUserByEmailOrThrow(email);
        String resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken);
        user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
        userRepository.save(user);
        emailService.sendPasswordResetEmail(email,resetToken);

        return new MessageResponse("Password reset email sent successfully! Please check your inbox.");
    }

    @Override
    public MessageResponse resetPassword(String token, String newPassword) {
        User user = userRepository.findByPasswordResetToken(token)
                .orElseThrow(()-> new InvalidTokenException("Invalid or expired reset token"));

        if(user.getPasswordResetTokenExpiry() == null || user.getPasswordResetTokenExpiry().isBefore(Instant.now())){
            throw new InvalidTokenException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        userRepository.save(user);

        return new MessageResponse("Password reset successfully. You can now log in with your new password");
    }

    @Override
    public MessageResponse changePassword(String email, String currentPassword, String newPassword) {
        User user = serviceUtil.getUserByEmailOrThrow(email);

        if(!passwordEncoder.matches(currentPassword,user.getPassword())){
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return new MessageResponse("Password changed Successfully");
    }

    @Override
    public LoginResponse currentUser(String email) {
        User user = serviceUtil.getUserByEmailOrThrow(email);
        return new LoginResponse(null,user.getEmail(),user.getFullName(),user.getRole().name());
    }


}
