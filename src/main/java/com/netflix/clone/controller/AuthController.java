package com.netflix.clone.controller;

import com.netflix.clone.dtos.request.*;
import com.netflix.clone.dtos.response.EmailValidationResponse;
import com.netflix.clone.dtos.response.LoginResponse;
import com.netflix.clone.dtos.response.MessageResponse;
import com.netflix.clone.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody UserRequest userRequest){
        return ResponseEntity.ok(authService.signUp(userRequest));

    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest){
        LoginResponse loginResponse = authService.login(loginRequest);
        return ResponseEntity.ok(loginResponse);

    }

    @GetMapping("/validate-email")
    public ResponseEntity<EmailValidationResponse> validateEmail(@RequestParam String email){
        return ResponseEntity.ok(authService.validateEmail(email));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<MessageResponse> verifyEmail(@RequestParam String email){
        return ResponseEntity.ok(authService.verifyEmail(email));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<MessageResponse> resendVerification(@Valid @RequestBody EmailRequest emailRequest){
        return ResponseEntity.ok(authService.resendVerification(emailRequest.getEmail()));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody EmailRequest emailRequest){
        return ResponseEntity.ok(authService.forgotPassword(emailRequest.getEmail()));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request){
        return ResponseEntity.ok(authService.resetPassword(request.getToken(),request.getNewPassword()));
    }

    @PostMapping("/change-password")
    public ResponseEntity<MessageResponse> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request){
        String email = authentication.getName();
        return ResponseEntity.ok(authService.changePassword(email,request.getCurrentPassword(),request.getNewPassword()));
    }

    @PostMapping("/current-user")
    public ResponseEntity<LoginResponse> currentUser(
            Authentication authentication){
        String email = authentication.getName();
        return ResponseEntity.ok(authService.currentUser(email));
    }
}
