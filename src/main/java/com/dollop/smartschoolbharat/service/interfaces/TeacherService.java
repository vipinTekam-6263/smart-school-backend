package com.dollop.smartschoolbharat.service.interfaces;

import com.dollop.smartschoolbharat.request.TeacherRegistrationRequest;
import com.dollop.smartschoolbharat.request.TeacherUpdateRequest;
import com.dollop.smartschoolbharat.request.TeacherVerifyOtpRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.PageResponse;
import com.dollop.smartschoolbharat.response.TeacherResponse;

public interface TeacherService {

    // ================= REGISTER (SEND OTP) =================
    ApiResponse<Void> registerTeacher(
            TeacherRegistrationRequest request);

    // ================= VERIFY OTP =================
    ApiResponse<Void> verifyTeacher(
            TeacherVerifyOtpRequest request);
    
    PageResponse<TeacherResponse> getAllTeachers(int page, int size);
    ApiResponse<Void> updateTeacher(Long id, TeacherUpdateRequest request);
    ApiResponse<Void> deleteTeacher(Long id);
    ApiResponse<Void> updateTeacherStatus(Long id);
}