package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.entity.Marks;
import com.dollop.smartschoolbharat.request.MarksEntryRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.service.interfaces.MarksService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/marks")
@RequiredArgsConstructor
public class MarksController {

    private final MarksService marksService;

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> enterMarks(
            @Valid @RequestBody MarksEntryRequest request) {

        return ResponseEntity.ok(
                marksService.enterMarks(request)
        );
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> updateMarks(
            @PathVariable Long id,
            @Valid @RequestBody MarksEntryRequest request) {

        return ResponseEntity.ok(
                marksService.updateMarks(id, request)
        );
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<Marks>>> getStudentMarks(
            @PathVariable Long studentId,
            @RequestParam Long academicYearId) {

        return ResponseEntity.ok(
                marksService.getStudentMarks(
                        studentId,
                        academicYearId
                )
        );
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMarks(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                marksService.deleteMarks(id)
        );
    }
    
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/publish/{examScheduleId}")
    public ResponseEntity<ApiResponse<Void>> publishResult(
            @PathVariable Long examScheduleId,
            @RequestParam Long schoolId) {

        return ResponseEntity.ok(
                marksService.publishResult(examScheduleId, schoolId)
        );
    }
    
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/enable/{examScheduleId}")
    public ResponseEntity<ApiResponse<Void>> enableMarksEntry(
            @PathVariable Long examScheduleId,
            @RequestParam Long schoolId) {

        return ResponseEntity.ok(
                marksService.enableMarksEntry(examScheduleId, schoolId)
        );
    }
}