package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.Otp;
import com.dollop.smartschoolbharat.enums.OtpType;
import com.dollop.smartschoolbharat.exception.InvalidOtpException;
import com.dollop.smartschoolbharat.repository.OtpRepository;
import com.dollop.smartschoolbharat.service.interfaces.OtpService;

@Service
public class OtpServiceImpl implements OtpService {

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Generate 6-digit OTP
    @Override
    public String generateOtp() {
        return String.valueOf(new Random().nextInt(900000) + 100000);
    }

    // Send OTP (example)
    @Override
    public void sendOtp(String username, String otp) {
        System.out.println("OTP sent to " + username + ": " + otp);
    }

    // Generate & save OTP
    @Override
    public String generateAndSaveOtp(String username, OtpType otpType) {
        String otp = generateOtp();
        LocalDateTime expiryTime = LocalDateTime.now(ZoneOffset.UTC).plusMinutes(5);

        Optional<Otp> existingOtp = otpRepository.findByUsernameAndOtpType(username, otpType);

        Otp otpEntity = existingOtp.orElse(Otp.builder().username(username).otpType(otpType).build());

        otpEntity.setOtpHash(passwordEncoder.encode(otp));
        otpEntity.setExpiryTime(expiryTime);
        otpEntity.setIsOtpUsed(false);

        otpRepository.save(otpEntity);

        sendOtp(username, otp);
        System.out.println("Generated OTP for " + username + ": " + otp);

        return otp;
    }

    // Verify OTP
    @Override
    public boolean verifyOtp(String username, String inputOtp, OtpType otpType) {
        Otp savedOtp = otpRepository
                .findTopByUsernameAndOtpTypeAndIsOtpUsedFalseOrderByIdDesc(username, otpType)
                .orElseThrow(() -> new InvalidOtpException("OTP not found"));

        if (savedOtp.isExpired()) {
            throw new InvalidOtpException("OTP expired");
        }

        if (!passwordEncoder.matches(inputOtp, savedOtp.getOtpHash())) {
            throw new InvalidOtpException("Invalid OTP");
        }

        savedOtp.setIsOtpUsed(true);
        otpRepository.save(savedOtp);
        return true;
    }
}