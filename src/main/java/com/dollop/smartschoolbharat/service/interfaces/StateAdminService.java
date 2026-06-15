package com.dollop.smartschoolbharat.service.interfaces;

import org.springframework.data.domain.Page;

import com.dollop.smartschoolbharat.request.StateAdminRegistrationRequest;
import com.dollop.smartschoolbharat.request.StateAdminUpdateRequest;
import com.dollop.smartschoolbharat.request.StateAdminVerifyOtpRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.StateAdminResponse;

public interface StateAdminService {

    // ================= REGISTRATION FLOW =================

    ApiResponse<Void> registerStateAdmin(StateAdminRegistrationRequest request);

    ApiResponse<Void> verifyStateAdminOtp(StateAdminVerifyOtpRequest request);

    // ================= UPDATE =================

    ApiResponse<Void> updateStateAdmin(StateAdminUpdateRequest request);

    // ================= GET ALL =================

    Page<StateAdminResponse> getAllStateAdmins(int page, int size);

    // ================= GET BY ID =================

    ApiResponse<StateAdminResponse> getStateAdminById(Long id);

    // ================= DELETE =================

    ApiResponse<Void> deleteStateAdmin(Long id);

    // ================= TOGGLE STATUS =================

    ApiResponse<Void> toggleStateAdminStatus(Long id, boolean isActive);

    // ================= COUNT =================

    long countStateAdmins();
}