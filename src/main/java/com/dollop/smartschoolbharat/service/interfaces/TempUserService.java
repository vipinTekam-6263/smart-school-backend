package com.dollop.smartschoolbharat.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dollop.smartschoolbharat.entity.TempUser;
import com.dollop.smartschoolbharat.request.TempUserRequest;
import com.dollop.smartschoolbharat.response.TempUserResponseDTO;

public interface TempUserService {
TempUserResponseDTO fetchPendingData(TempUserRequest requests);
	
	public Page<TempUser> findAllByStatus(String status, Pageable pageable);

}
