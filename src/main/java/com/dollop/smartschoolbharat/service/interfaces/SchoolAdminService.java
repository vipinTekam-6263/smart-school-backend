package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.request.*;
import com.dollop.smartschoolbharat.response.*;

public interface SchoolAdminService {

    // OTP Registration
    ApiResponse<Void> registerSchoolAdmin(
            SchoolAdminRegistrationRequest request);

    ApiResponse<Void> verifySchoolAdmin(
            StateAdminVerifyOtpRequest request);

    // Assign existing user
    ApiResponse<Long> assignSchoolAdmin(
            Long userId,
            Long schoolId,
            Long loggedInUserId);

    // Deactivate
    ApiResponse<Void> deactivateSchoolAdmin(
            Long schoolAdminId,
            Long loggedInUserId);

    // Get by school
    ApiResponse<List<SchoolAdminResponse>> getAdminsBySchool(
            Long schoolId,
            Long loggedInUserId);

    // Toggle status
    ApiResponse<Void> toggleSchoolAdminStatus(
            Long id,
            boolean isActive);

    // Count
    long countSchoolAdmins();
}