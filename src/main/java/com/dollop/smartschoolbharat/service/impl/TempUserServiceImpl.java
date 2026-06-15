package com.dollop.smartschoolbharat.service.impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.TempUser;
import com.dollop.smartschoolbharat.enums.OtpType;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.TempUserRepository;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.request.TempUserRequest;
import com.dollop.smartschoolbharat.response.TempUserResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.OtpService;
import com.dollop.smartschoolbharat.service.interfaces.TempUserService;
@Service
public class TempUserServiceImpl  implements TempUserService{

	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private TempUserRepository tempUserRepository;
	
	@Autowired
	private OtpService otpService;
	@Override
	public TempUserResponseDTO fetchPendingData(TempUserRequest request) {
		TempUser user= tempUserRepository.findByEmailOrMobile(request.getContact(),request.getContact())
			    .orElseThrow(() -> new ResourseNotFoundException("No pending data is found"));				
	    String otp = otpService.generateAndSaveOtp(request.getContact(), OtpType.REGISTER);
	    TempUserResponseDTO response = TempUserResponseDTO.builder()
	            .id(user.getId())
	            .email(user.getEmail())
	            .mobile(user.getMobile())
	            .role(user.getRole())
	            .status("PENDING")
	            .otp(otp)
	            .build();

	    return response;	
	    }

	@Override
	public Page<TempUser> findAllByStatus(String status, Pageable pageable) {
		
	    return tempUserRepository.findAllByStatus(status, pageable);
	}


}
