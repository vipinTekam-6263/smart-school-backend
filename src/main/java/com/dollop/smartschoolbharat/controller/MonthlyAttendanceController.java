package com.dollop.smartschoolbharat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.MonthlyAttendanceReportResponse;
import com.dollop.smartschoolbharat.service.interfaces.MonthlyAttendanceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/attendance/monthly")
@RequiredArgsConstructor
public class MonthlyAttendanceController {

    private final MonthlyAttendanceService monthlyAttendanceService;

    @PreAuthorize("hasAnyRole('TEACHER','SCHOOL_ADMIN')")
    @GetMapping("/student/{studentClassId}")
    public ResponseEntity<ApiResponse<MonthlyAttendanceReportResponse>>
    getStudentMonthlyAttendance(
            @PathVariable Long studentClassId,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(
                monthlyAttendanceService.getStudentMonthlyReport(
                        studentClassId,
                        year,
                        month
                )
        );
    }

    @PreAuthorize("hasAnyRole('TEACHER','SCHOOL_ADMIN')")
    @GetMapping("/section/{sectionId}")
    public ResponseEntity<ApiResponse<MonthlyAttendanceReportResponse>>
    getSectionMonthlyAttendance(
            @PathVariable Long sectionId,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(
                monthlyAttendanceService.getSectionMonthlyReport(
                        sectionId,
                        year,
                        month
                )
        );
    }
}