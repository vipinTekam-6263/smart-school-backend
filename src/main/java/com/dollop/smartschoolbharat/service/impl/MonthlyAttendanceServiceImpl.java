package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.dollop.smartschoolbharat.entity.Attendance;
import com.dollop.smartschoolbharat.enums.AttendanceStatus;
import com.dollop.smartschoolbharat.repository.AttendanceRepository;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.MonthlyAttendanceReportResponse;
import com.dollop.smartschoolbharat.service.interfaces.MonthlyAttendanceService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MonthlyAttendanceServiceImpl implements MonthlyAttendanceService {

    private final AttendanceRepository attendanceRepository;

    // ================= STUDENT REPORT =================
    @Override
    public ApiResponse<MonthlyAttendanceReportResponse>
    getStudentMonthlyReport(Long schoolClassId, int year, int month) {  // ✅ schoolClassId

        validateYearMonth(year, month);

        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Attendance> list =
                attendanceRepository
                        .findByStudentClassIdAndAttendanceDateBetweenAndIsDeletedFalse(  // ✅ Fixed
                                schoolClassId, start, end
                        );

        return buildResponse(list, "Student monthly attendance fetched");
    }

    // ================= SECTION REPORT =================
    @Override
    public ApiResponse<MonthlyAttendanceReportResponse>
    getSectionMonthlyReport(Long sectionId, int year, int month) {

        validateYearMonth(year, month);

        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Attendance> list =
                attendanceRepository
                        .findByStudentClassIdAndAttendanceDateBetweenAndIsDeletedFalse(
                                sectionId, start, end);
        return buildResponse(list, "Section monthly attendance fetched");
    }

    // ================= COMMON BUILDER =================
    private ApiResponse<MonthlyAttendanceReportResponse> buildResponse(
            List<Attendance> attendances,
            String message) {

        long present = 0, late = 0, halfDay = 0, absent = 0, leave = 0;

        for (Attendance a : attendances) {
            switch (a.getStatus()) {
                case PRESENT -> present++;
                case LATE -> late++;
                case HALF_DAY -> halfDay++;
                case ABSENT -> absent++;
                case LEAVE -> leave++;
            }
        }

        long totalDays = present + late + halfDay + absent + leave;

        double percentage =
                totalDays == 0
                        ? 0
                        : ((double) (present + late + (halfDay * 0.5))
                        / totalDays) * 100;

        MonthlyAttendanceReportResponse report =
                MonthlyAttendanceReportResponse.builder()
                        .totalDays(totalDays)
                        .presentDays(present)
                        .lateDays(late)
                        .halfDays(halfDay)
                        .absentDays(absent)
                        .leaveDays(leave)
                        .attendancePercentage(
                                Math.round(percentage * 100.0) / 100.0
                        )
                        .build();

        return ApiResponse.<MonthlyAttendanceReportResponse>builder()
                .status(true)
                .message(
                        attendances.isEmpty()
                                ? "No attendance found"
                                : message
                )
                .data(report)
                .build();
    }

    // ================= VALIDATION =================
    private void validateYearMonth(int year, int month) {

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        if (year < 2000) {
            throw new IllegalArgumentException("Invalid year");
        }
    }
}