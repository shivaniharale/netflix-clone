package com.netflix.clone.service;

import com.netflix.clone.dtos.request.LoginRequest;
import com.netflix.clone.dtos.request.UserRequest;
import com.netflix.clone.dtos.response.EmailValidationResponse;
import com.netflix.clone.dtos.response.LoginResponse;
import com.netflix.clone.dtos.response.MessageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;

public interface AuthService {

    MessageResponse signUp(@Valid UserRequest userRequest);


    LoginResponse login(@Valid LoginRequest loginRequest);

    EmailValidationResponse validateEmail(String email);

    MessageResponse verifyEmail(String email);

    MessageResponse resendVerification(@Email(message = "Invalid email format") @NotBlank(message = "Email is required") String email);

    MessageResponse forgotPassword(@Email(message = "Invalid email format") @NotBlank(message = "Email is required") String email);

    MessageResponse resetPassword(String token ,@NotBlank @Size(min = 6, message = "New password must be at least 6 characters") String newPassword);

    MessageResponse changePassword(String email, @NotBlank(message = "Current password is required") String currentPassword, @NotBlank(message = "New password is required") String newPassword);

    LoginResponse currentUser(String email);
}
