package com.dollop.smartschoolbharat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.service.interfaces.StudentClassService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student-classes")
@RequiredArgsConstructor
public class StudentClassController {

    private final StudentClassService studentClassService;

    @PostMapping("/assign")
    public ResponseEntity<ApiResponse<Long>> assignStudentToClass(
            @RequestParam Long studentId,
            @RequestParam Long schoolId,
            @RequestParam Long classId,
            @RequestParam Long sectionId,
            @RequestParam Long academicYearId   // ✅ REQUIRED
    ) {

        ApiResponse<Long> response =
                studentClassService.assignStudentToClass(
                        studentId,
                        schoolId,
                        classId,
                        sectionId,
                        academicYearId
                );

        return ResponseEntity.ok(response);
    }
}
