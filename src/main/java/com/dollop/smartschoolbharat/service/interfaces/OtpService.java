package com.dollop.smartschoolbharat.service.interfaces;

import com.dollop.smartschoolbharat.enums.OtpType;

public interface OtpService {
	String generateOtp();
	void sendOtp(String username, String otp); // matches interface
	boolean verifyOtp(String username, String inputOtp, OtpType otpType);
	String generateAndSaveOtp(String contact, OtpType otpType);
	
}
