package com.dollop.smartschoolbharat.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.entity.Attendance;
import com.dollop.smartschoolbharat.request.AttendanceMarkRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.attendanceresponceDto;
import com.dollop.smartschoolbharat.service.interfaces.AttendanceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PreAuthorize("hasAnyRole('TEACHER','STAFF')")
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> markAttendance(
            @Valid @RequestBody AttendanceMarkRequest request) {

        return ResponseEntity.ok(
                attendanceService.markAttendance(request)
        );
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/{attendanceId}")
    public ResponseEntity<ApiResponse<Void>> updateAttendance(
            @PathVariable Long attendanceId,
            @Valid @RequestBody AttendanceMarkRequest request) {

        return ResponseEntity.ok(
                attendanceService.updateAttendance(attendanceId, request)
        );
    }

    @PreAuthorize("hasAnyRole('TEACHER','SCHOOL_ADMIN')")
    @GetMapping("/section")
    public ResponseEntity<ApiResponse<List<attendanceresponceDto>>> getSectionAttendance(
            @RequestParam Long sectionId,
            @RequestParam LocalDate date) {

        return ResponseEntity.ok(
                attendanceService.getSectionAttendance(sectionId, date)
        );
    }

    @PreAuthorize("hasRole('TEACHER')")
    @DeleteMapping("/{attendanceId}")
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(
            @PathVariable Long attendanceId) {

        return ResponseEntity.ok(
                attendanceService.deleteAttendance(attendanceId)
        );
    }
    
    @GetMapping("/monthly")
    @PreAuthorize("hasAnyRole('TEACHER','SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<List<attendanceresponceDto>>> getMonthlyAttendance(
            @RequestParam Long studentClassId,
            @RequestParam int year,
            @RequestParam int month
    ) {

        ApiResponse<List<attendanceresponceDto>> response =
                attendanceService.getStudentMonthlyReport(studentClassId, year, month);

        return ResponseEntity.ok(response);
    }
    
    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<Void>> markBulkAttendance(
            @RequestBody List<AttendanceMarkRequest> request) {

        return ResponseEntity.ok(
                attendanceService.markBulkAttendance(request)
        );
    }
}