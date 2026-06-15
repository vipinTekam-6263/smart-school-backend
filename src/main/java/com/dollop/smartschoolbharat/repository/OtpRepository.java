package com.dollop.smartschoolbharat.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.Otp;
import com.dollop.smartschoolbharat.enums.OtpType;

public interface OtpRepository  extends JpaRepository<Otp,Long>{
//	Otp findByMobileNumber(String mobileNumber);

	//Optional<Otp> findTopByUsernameAndOtpTypeAndUsedFalseOrderByIdDesc(String username, String otp);

//	Optional<Otp>findByUsername(String username);
	
	Optional<Otp> findByUsernameAndOtpType(String username, OtpType otpType);

	Optional<Otp> findTopByUsernameAndOtpTypeAndIsOtpUsedFalseOrderByIdDesc(String username, OtpType otpType);
}
