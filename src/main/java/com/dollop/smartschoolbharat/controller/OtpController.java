package com.dollop.smartschoolbharat.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.enums.OtpType;
import com.dollop.smartschoolbharat.response.OtpResponse;
import com.dollop.smartschoolbharat.service.interfaces.OtpService;

@RestController
@RequestMapping("/api/otp")
@RequiredArgsConstructor
public class OtpController {

    private final OtpService otpService;

    @PostMapping("/send")
    public ResponseEntity<OtpResponse> sendOtp(
            @RequestParam String username,
            @RequestParam OtpType otpType
    ) {

        String otp = otpService.generateAndSaveOtp(username, otpType);
        otpService.sendOtp(username, otp);

        return ResponseEntity.ok(
                OtpResponse.builder()
                        .status(true)
                        .message("OTP sent successfully")
                        .token(null)
                        .build()
        );
    }

    @PostMapping("/verify")
    public ResponseEntity<OtpResponse> verifyOtp(
            @RequestParam String contact,
            @RequestParam String otp,
            @RequestParam OtpType otpType
    ) {

        boolean valid = otpService.verifyOtp(contact, otp, otpType);

        if (!valid) {
            return ResponseEntity.ok(
                    OtpResponse.builder()
                            .status(false)
                            .message("Invalid OTP")
                            .token(null)
                            .build()
            );
        }

        return ResponseEntity.ok(
                OtpResponse.builder()
                        .status(true)
                        .message("OTP verified successfully")
                        .token(null)
                        .build()
        );
    }
}