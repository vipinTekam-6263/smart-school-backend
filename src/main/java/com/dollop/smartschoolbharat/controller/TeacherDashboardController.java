package com.dollop.smartschoolbharat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.response.TeacherDashboardResponseDto;
import com.dollop.smartschoolbharat.service.interfaces.TeacherDashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/teacher-dashboard")
@RequiredArgsConstructor
public class TeacherDashboardController {
	private final TeacherDashboardService teacherDashboardService;

	@GetMapping
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<TeacherDashboardResponseDto> getDashboard() {

        TeacherDashboardResponseDto response =
                teacherDashboardService.getDashboard();

        return ResponseEntity.ok(response);
    }
}
