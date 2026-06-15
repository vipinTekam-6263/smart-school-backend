package com.dollop.smartschoolbharat.service.interfaces;

import java.time.LocalDate;
import java.util.List;

import com.dollop.smartschoolbharat.entity.Attendance;
import com.dollop.smartschoolbharat.request.AttendanceMarkRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.attendanceresponceDto;

public interface AttendanceService {

    // ================= MARK =================
    ApiResponse<Long> markAttendance(AttendanceMarkRequest request);

    // ================= UPDATE =================
    ApiResponse<Void> updateAttendance(
            Long attendanceId,
            AttendanceMarkRequest request
    );

    // ================= SECTION WISE =================
    ApiResponse<List<attendanceresponceDto>> getSectionAttendance(
            Long sectionId,
            LocalDate date
    );

    // ================= DATE RANGE =================
    ApiResponse<List<attendanceresponceDto>> getStudentMonthlyAttendance(
            Long studentClassId,
            LocalDate startDate,
            LocalDate endDate
    );

    // ================= MONTHLY REPORT =================
    ApiResponse<List<attendanceresponceDto>> getStudentMonthlyReport(
            Long studentClassId,
            int year,
            int month
    );

    // ================= DELETE =================
    ApiResponse<Void> deleteAttendance(Long attendanceId);
    ApiResponse<Void> markBulkAttendance(List<AttendanceMarkRequest> request);
    
}