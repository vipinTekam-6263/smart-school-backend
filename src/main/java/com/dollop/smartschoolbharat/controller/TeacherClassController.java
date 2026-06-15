package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.entity.TeacherClass;
import com.dollop.smartschoolbharat.request.TeacherClassAssignRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.TeacherClassResponse;
import com.dollop.smartschoolbharat.service.interfaces.TeacherClassService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/teacher-classes")
@RequiredArgsConstructor
public class TeacherClassController {

    private final TeacherClassService teacherClassService;

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<TeacherClassResponse>> assignTeacher(
            @Valid @RequestBody TeacherClassAssignRequest request) {

        return ResponseEntity.ok(
                teacherClassService.assignTeacherToClass(request)
        );
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @GetMapping("/teacher/{teacherId}/classes")
    public ResponseEntity<ApiResponse<List<TeacherClassResponse>>> getTeacherClasses(
            @PathVariable Long teacherId,
            @RequestParam Long academicYearId) {

        return ResponseEntity.ok(
                teacherClassService.getTeacherClasses(
                        teacherId,
                        academicYearId
                )
        );
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @DeleteMapping("/{teacherClassId}")
    public ResponseEntity<ApiResponse<Void>> removeTeacherFromClass(
            @PathVariable Long teacherClassId) {

        return ResponseEntity.ok(
                teacherClassService.removeTeacherFromClass(teacherClassId)
        );
    }
}