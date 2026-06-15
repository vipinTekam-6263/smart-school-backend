package com.dollop.smartschoolbharat.service.interfaces;

import com.dollop.smartschoolbharat.request.ParentRegistrationRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.ParentDashboardResponse;
import com.dollop.smartschoolbharat.response.ParentResponseDTO;

public interface ParentService {

    // ================= CREATE =================
    ApiResponse<Long> createParent(ParentRegistrationRequest request);

    // ================= GET BY ID =================
    ApiResponse<ParentResponseDTO> getParentById(Long parentId);

    // ================= GET BY USER ID =================
    ApiResponse<ParentResponseDTO> getParentByUserId(Long userId);

    // ================= SOFT DELETE =================
    ApiResponse<Void> deactivateParent(Long parentId);

    // ================= DASHBOARD =================
    ApiResponse<ParentDashboardResponse> getParentDashboard(
            Long studentId,
            Long academicYearId
    );
}