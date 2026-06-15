package com.dollop.smartschoolbharat.service.interfaces;

import org.springframework.data.domain.Page;

import com.dollop.smartschoolbharat.request.DistrictRegistrationRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.DistrictResponse;

public interface DistrictService {
		
	ApiResponse<Void> addDistrict(DistrictRegistrationRequest request);
	
    Page<DistrictResponse> getAllDistricts(int page, int size);
    
    ApiResponse<DistrictResponse> getDistrictById(Long id);

    ApiResponse<Void> updateDistrict(Long id, DistrictRegistrationRequest request);

    ApiResponse<Void> deleteDistrict(Long id);

}
