package com.dollop.smartschoolbharat.service.interfaces;

import com.dollop.smartschoolbharat.enums.OtpType;
import com.dollop.smartschoolbharat.request.LoginRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.LoginResponse;
import com.dollop.smartschoolbharat.response.varifyOtpResponse;

public interface AuthService {

    // ================= LOGIN =================
    ApiResponse<LoginResponse> login(LoginRequest request);

    // ================= OTP =================
    ApiResponse<Void> sendOtp(String username, OtpType otpType);

    ApiResponse<varifyOtpResponse> verifyLoginOtp(String username, String otp);

    // ================= FORGOT PASSWORD =================
    ApiResponse<Void> forgotPassword(String username);
    ApiResponse<varifyOtpResponse> verifyForgotPasswordOtp(String username, String otp);
    // ================= RESET PASSWORD (NEW ADD) =================
    ApiResponse<Void> resetPassword(String username, String otp, String newPassword);
}