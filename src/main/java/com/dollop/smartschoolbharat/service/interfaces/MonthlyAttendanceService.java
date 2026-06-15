package com.dollop.smartschoolbharat.service.interfaces;

import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.MonthlyAttendanceReportResponse;

public interface MonthlyAttendanceService {

    // Student Monthly Report
    ApiResponse<MonthlyAttendanceReportResponse> getStudentMonthlyReport(
            Long studentClassId,
            int year,
            int month
    );

    // Section Monthly Report
    ApiResponse<MonthlyAttendanceReportResponse> getSectionMonthlyReport(
            Long sectionId,
            int year,
            int month
    );
}