package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import org.springframework.data.domain.Page;

import com.dollop.smartschoolbharat.request.PaginationRequest;
import com.dollop.smartschoolbharat.request.SchoolCreateRequest;
import com.dollop.smartschoolbharat.request.SchoolUpdateRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.SchoolResponse;

public interface SchoolService {

    // ================= CREATE =================
    ApiResponse<Long> createSchool(
            SchoolCreateRequest request,
            Long districtAdminId
    );

    // ================= UPDATE =================
    ApiResponse<Void> updateSchool(
            Long schoolId,
            SchoolUpdateRequest request
    );

    // ================= SOFT DELETE =================
    ApiResponse<Void> deleteSchool(Long schoolId);

    // ================= GET BY ID =================
    ApiResponse<SchoolResponse> getSchoolById(Long schoolId);

    // ================= GET BY DISTRICT (PAGINATION) =================
    ApiResponse<Page<SchoolResponse>> getSchoolsByDistrict(
            Long districtId,
            PaginationRequest request
    );
    
    Page<SchoolResponse> getAllSchools(int page, int size);
    long getActiveSchoolsCount();
}