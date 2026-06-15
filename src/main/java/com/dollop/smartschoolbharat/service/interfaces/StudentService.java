package com.dollop.smartschoolbharat.service.interfaces;

import org.springframework.data.domain.Page;

import com.dollop.smartschoolbharat.request.*;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.StudentResponse;

public interface StudentService {

	 // ================= OTP REGISTRATION =================
    ApiResponse<Void> registerStudent(StudentRegistrationRequest request);

    ApiResponse<Void> verifyStudent(StudentVerifyOtpRequest request);

    // ================= LIST + PAGINATION =================
    Page<StudentResponse> getStudents(int page, int size);
     ApiResponse<Void> updateStudent(Long id, StudentRegistrationRequest request);
     public void deleteStudent(Long id);
     long getActiveStudentsCount();
}