package com.dollop.smartschoolbharat.service.interfaces;

import org.springframework.data.domain.Page;

import com.dollop.smartschoolbharat.request.DistrictAdminRequest;
import com.dollop.smartschoolbharat.request.DistrictAdminUpdateRequest;
import com.dollop.smartschoolbharat.request.DistrictAdminVerifyOtpRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.DistrictAdminResponse;

public interface DistrictAdminService {

    ApiResponse<Void> registerDistrictAdmin(DistrictAdminRequest request);

    ApiResponse<Void> verifyDistrictAdmin(DistrictAdminVerifyOtpRequest  request);

    ApiResponse<Void> updateDistrictAdmin(DistrictAdminUpdateRequest request);

    Page<DistrictAdminResponse> getAllDistrictAdmins(int page, int size);

    ApiResponse<DistrictAdminResponse> getDistrictAdminById(Long id);

    ApiResponse<Void> deleteDistrictAdmin(Long id);

    ApiResponse<Void> toggleDistrictAdminStatus(Long id, boolean isActive);

    long countDistrictAdmins();

    Page<DistrictAdminResponse> searchDistrictAdmins(
            String name,
            Long districtId,
            int page,
            int size);
}