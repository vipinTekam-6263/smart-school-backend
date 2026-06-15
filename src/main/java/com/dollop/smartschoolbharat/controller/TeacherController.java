package com.dollop.smartschoolbharat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.entity.Teacher;
import com.dollop.smartschoolbharat.request.TeacherRegistrationRequest;
import com.dollop.smartschoolbharat.request.TeacherUpdateRequest;
import com.dollop.smartschoolbharat.request.TeacherVerifyOtpRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.PageResponse;
import com.dollop.smartschoolbharat.response.TeacherResponse;
import com.dollop.smartschoolbharat.service.interfaces.TeacherService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> registerTeacher(
            @Valid @RequestBody TeacherRegistrationRequest request) {

        return ResponseEntity.ok(
                teacherService.registerTeacher(request)
        );
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verifyTeacher(
            @Valid @RequestBody TeacherVerifyOtpRequest request) {

        return ResponseEntity.ok(
                teacherService.verifyTeacher(request)
        );
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    @GetMapping
    public ResponseEntity<PageResponse<TeacherResponse>> getAllTeachers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                teacherService.getAllTeachers(page, size)
        );
    }
    
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> updateTeacher(
            @PathVariable Long id,
            @Valid @RequestBody TeacherUpdateRequest request) {

        return ResponseEntity.ok(
                teacherService.updateTeacher(id, request)
        );
    }


    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTeacher(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                teacherService.deleteTeacher(id)
        );
    }
    
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateTeacherStatus(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                teacherService.updateTeacherStatus(id)
        );
    }
}