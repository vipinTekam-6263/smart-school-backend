package com.dollop.smartschoolbharat.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.OtpType;
import com.dollop.smartschoolbharat.enums.UserStatus;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.request.LoginRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.LoginResponse;
import com.dollop.smartschoolbharat.response.varifyOtpResponse;
import com.dollop.smartschoolbharat.service.interfaces.AuthService;
import com.dollop.smartschoolbharat.service.interfaces.OtpService;
import com.dollop.smartschoolbharat.util.JwtUtils;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OtpService otpService;

    @Autowired
    private JwtUtils utils;
    
    @Autowired
    private UserDetailsService userDetailsService;

    // ================= LOGIN (SEND OTP) =================
    @Override
    public ApiResponse<LoginResponse> login(LoginRequest request) {

        if (request == null) {
            return ApiResponse.<LoginResponse>builder()
                    .status(false)
                    .message("request cannot be null")
                    .build();
        }

        if (request.getUsername() == null) {
            return ApiResponse.<LoginResponse>builder()
                    .status(false)
                    .message("username is required")
                    .build();
        }

        String username = request.getUsername().trim();

        User user = fetchUser(username);

        if (user == null) {
            return ApiResponse.<LoginResponse>builder()
                    .status(false)
                    .message("invalid username or password")
                    .build();
        }

        if (!user.getStatus().equals(UserStatus.ACTIVE)) {
            return ApiResponse.<LoginResponse>builder()
                    .status(false)
                    .message("user is inactive")
                    .build();
        }

        // ❌ OTP removed from here

        return ApiResponse.<LoginResponse>builder()
                .status(true)
                .message("User verified successfully")
                .build();
    }
    // ================= VERIFY OTP (FINAL LOGIN) =================
    @Override
    public ApiResponse<varifyOtpResponse> verifyLoginOtp(String username, String otp) {

        System.out.println("=== LOGIN OTP VERIFY HIT ===");
        System.out.println("Username: " + username);
        System.out.println("OTP: " + otp);

        User user = fetchUser(username);

        if (user == null) {
            throw new ResourseNotFoundException("User not found");
        }

        String contact = username.contains("@") ? user.getEmail() : user.getMobile();

        System.out.println("Contact used (LOGIN): " + contact);
        System.out.println("OTP TYPE USED: LOGIN");

        boolean valid = otpService.verifyOtp(contact, otp, OtpType.LOGIN);

        System.out.println("OTP VALID?: " + valid);

        if (!valid) {
            return ApiResponse.<varifyOtpResponse>builder()
                    .status(false)
                    .message("Invalid OTP (LOGIN)")
                    .build();
        }

        String token = utils.generateLoginToken(user);

        return ApiResponse.<varifyOtpResponse>builder()
                .status(true)
                .message("Login successful")
                .data(varifyOtpResponse.builder()
                        .token(token)
                        .role(user.getRole())
                        .schoolId(user.getSchool() != null ? user.getSchool().getId() : null)
                        .build())
                .build();
    }
    
    
    
    
    
    
    @Override
    public ApiResponse<varifyOtpResponse> verifyForgotPasswordOtp(String username, String otp) {

        System.out.println("===== VERIFY FORGOT PASSWORD OTP HIT =====");
        System.out.println("USERNAME: " + username);
        System.out.println("ENTERED OTP: " + otp);

        User user = fetchUser(username);

        System.out.println("USER FOUND: " + (user != null));

        if (user == null) {
            throw new ResourseNotFoundException("User not found");
        }

        String contact;

        if (username.contains("@")) {
            contact = user.getEmail();
        } else {
            contact = user.getMobile();
        }

        System.out.println("CONTACT USED FOR VERIFY: " + contact);
        System.out.println("EXPECTED OTP TYPE: FORGET_PASSWORD");

        // ================= VERIFY OTP =================
        boolean valid = otpService.verifyOtp(contact, otp, OtpType.FORGET_PASSWORD);

        System.out.println("OTP VALID RESULT: " + valid);

        if (!valid) {
            System.out.println(" OTP FAILED FOR RESET PASSWORD");

            return ApiResponse.<varifyOtpResponse>builder()
                    .status(false)
                    .message("Invalid OTP")
                    .build();
        }

        System.out.println("✅ OTP VERIFIED SUCCESSFULLY");

        // ================= RESPONSE =================
        varifyOtpResponse response = varifyOtpResponse.builder()
                .token(null)
                .role(user.getRole())
                .schoolId(user.getSchool() != null ? user.getSchool().getId() : null)
                .build();

        return ApiResponse.<varifyOtpResponse>builder()
                .status(true)
                .message("OTP verified for password reset")
                .data(response)
                .build();
    }    
    // ================= COMMON FETCH USER =================
    private User fetchUser(String username) {

        if (username.contains("@")) {
            return userRepository.findByEmailIgnoreCase(username.trim().toLowerCase()).orElse(null);
        } else {
            return userRepository.findByMobile(username.trim()).orElse(null);
        }
    }


    @Override
    public ApiResponse<Void> forgotPassword(String username) {

        System.out.println("===== FORGOT PASSWORD METHOD HIT =====");
        System.out.println("USERNAME: " + username);

        User user = fetchUser(username);

        System.out.println("USER FOUND: " + (user != null));

        if (user == null) {
            throw new ResourseNotFoundException("User not found");
        }

        String contact;

        if (username.contains("@")) {
            contact = user.getEmail();
        } else {
            contact = user.getMobile();
        }

        System.out.println("CONTACT SELECTED: " + contact);
        System.out.println("OTP TYPE: FORGET_PASSWORD");

        String otp = otpService.generateAndSaveOtp(contact, OtpType.FORGET_PASSWORD);

        System.out.println("GENERATED OTP: " + otp);
        System.out.println("STORED KEY: " + contact + "_FORGET_PASSWORD");

        otpService.sendOtp(contact, otp);

        System.out.println("OTP SENT SUCCESSFULLY FOR FORGOT PASSWORD");

        return ApiResponse.<Void>builder()
                .status(true)
                .message("OTP sent for password reset")
                .build();
    }

	@Override
	public ApiResponse<Void> sendOtp(String username, OtpType otpType) {

	    System.out.println("===== SEND OTP METHOD HIT =====");
	    System.out.println("USERNAME: " + username);
	    System.out.println("OTP TYPE RECEIVED: " + otpType);

	    User user = fetchUser(username);

	    System.out.println("USER FOUND: " + (user != null));

	    if (user == null) {
	        throw new ResourseNotFoundException("User not found");
	    }

	    String contact;

	    if (username.contains("@")) {
	        contact = user.getEmail();
	    } else {
	        contact = user.getMobile();
	    }

	    System.out.println("CONTACT SELECTED: " + contact);

	    String otp = otpService.generateAndSaveOtp(contact, otpType);

	    System.out.println("GENERATED OTP: " + otp);
	    System.out.println("SAVED AGAINST KEY: " + contact + "_" + otpType);

	    otpService.sendOtp(contact, otp);

	    System.out.println("OTP SENT SUCCESSFULLY");

	    return ApiResponse.<Void>builder()
	            .status(true)
	            .message("OTP sent successfully")
	            .build();
	}	
	@Override
	public ApiResponse<Void> resetPassword(String username, String otp, String newPassword) {

	    System.out.println("===== RESET PASSWORD METHOD HIT =====");
	    System.out.println("USERNAME: " + username);
	    System.out.println("ENTERED OTP: " + otp);
	    System.out.println("NEW PASSWORD RECEIVED: " + (newPassword != null));

	    User user = fetchUser(username);

	    System.out.println("USER FOUND: " + (user != null));

	    if (user == null) {
	        throw new ResourseNotFoundException("User not found");
	    }

	    // ================= PASSWORD VALIDATION =================
	    if (newPassword == null || newPassword.length() < 6) {
	        System.out.println("❌ PASSWORD VALIDATION FAILED");

	        return ApiResponse.<Void>builder()
	                .status(false)
	                .message("Password must be at least 6 characters")
	                .build();
	    }

	    // ================= ENCRYPT PASSWORD =================
	    System.out.println("Encrypting password...");
	    String encodedPassword = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
	            .encode(newPassword);

	    // ================= UPDATE USER =================
	    user.setPassword(encodedPassword);
	    userRepository.save(user);

	    System.out.println("✅ PASSWORD UPDATED SUCCESSFULLY FOR: " + username);

	    return ApiResponse.<Void>builder()
	            .status(true)
	            .message("Password reset successful")
	            .build();
	}
	}