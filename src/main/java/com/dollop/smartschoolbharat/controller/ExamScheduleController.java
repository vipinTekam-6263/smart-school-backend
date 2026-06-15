package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.request.ExamScheduleRequest;
import com.dollop.smartschoolbharat.response.AcademicYearResponseDTO;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.ExamScheduleResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.ExamScheduleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamScheduleController {

    private final ExamScheduleService examScheduleService;

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createExam(
            @Valid @RequestBody ExamScheduleRequest request) {

        return ResponseEntity.ok(
                examScheduleService.createExamSchedule(request)
        );
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> updateExam(
            @PathVariable Long id,
            @Valid @RequestBody ExamScheduleRequest request) {

        return ResponseEntity.ok(
                examScheduleService.updateExamSchedule(id, request)
        );
    }

	    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
	    @GetMapping("/school/{schoolId}")
	    public ResponseEntity<ApiResponse<List<ExamScheduleResponseDTO>>> getSchoolExams(
	            @PathVariable Long schoolId,
	            @RequestParam Long academicYearId) {
	
	        return ResponseEntity.ok(
	                examScheduleService.getSchoolExams(
	                        schoolId,
	                        academicYearId
	                )
	        );
	    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExam(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                examScheduleService.deleteExamSchedule(id)
        );
    }
    
    @GetMapping(value = "/academic-years/{schoolId}", produces = "application/json")
    public ResponseEntity<ApiResponse<List<AcademicYearResponseDTO>>> getAcademicYears(
            @PathVariable Long schoolId) {

        return ResponseEntity.ok(
                examScheduleService.getAllAcademicYears(schoolId)
        );
    }	
}