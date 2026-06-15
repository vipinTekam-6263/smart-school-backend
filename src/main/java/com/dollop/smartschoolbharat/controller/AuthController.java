package com.dollop.smartschoolbharat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.request.LoginRequest;
import com.dollop.smartschoolbharat.request.OtpVerifyRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.LoginResponse;
import com.dollop.smartschoolbharat.response.varifyOtpResponse;
import com.dollop.smartschoolbharat.service.interfaces.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {

        ApiResponse<LoginResponse> response = authService.login(request);

        if (Boolean.TRUE.equals(response.isStatus())) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<varifyOtpResponse>> verifyOtp(
            @RequestBody OtpVerifyRequest request) {

        ApiResponse<varifyOtpResponse> response =
                authService.verifyLoginOtp(request.getUsername(), request.getOtp());

        if (Boolean.TRUE.equals(response.isStatus())) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @RequestParam String username) {

        ApiResponse<Void> response = authService.forgotPassword(username);

        if (Boolean.TRUE.equals(response.isStatus())) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @RequestParam String username,
            @RequestParam String otp,
            @RequestParam String newPassword) {

        ApiResponse<Void> response =
                authService.resetPassword(username, otp, newPassword);

        if (Boolean.TRUE.equals(response.isStatus())) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    @PostMapping("/verify-forgot-password-otp")
    public ResponseEntity<ApiResponse<varifyOtpResponse>> verifyForgotPasswordOtp(
            @RequestParam String username,
            @RequestParam String otp) {

        ApiResponse<varifyOtpResponse> response =
                authService.verifyForgotPasswordOtp(username, otp);

        if (Boolean.TRUE.equals(response.isStatus())) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}