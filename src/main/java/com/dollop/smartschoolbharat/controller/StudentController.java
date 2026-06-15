	package com.dollop.smartschoolbharat.controller;
	
	import java.util.Map;

import org.springframework.data.domain.Page;
	import org.springframework.http.ResponseEntity;
	import org.springframework.security.access.prepost.PreAuthorize;
	import org.springframework.web.bind.annotation.*;
	
	import com.dollop.smartschoolbharat.request.StudentRegistrationRequest;
	import com.dollop.smartschoolbharat.request.StudentVerifyOtpRequest;
	import com.dollop.smartschoolbharat.response.ApiResponse;
	import com.dollop.smartschoolbharat.response.StudentResponse;
	import com.dollop.smartschoolbharat.service.interfaces.StudentService;
	
	import jakarta.validation.Valid;
	import lombok.RequiredArgsConstructor;
	
	@RestController
	@RequestMapping("/api/students")
	@RequiredArgsConstructor
	public class StudentController {
	
	    private final StudentService studentService;
	
	    
	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
	    @PostMapping("/register")
	    public ResponseEntity<ApiResponse<Void>> registerStudent(
	            @Valid @RequestBody StudentRegistrationRequest request) {
	
	        return ResponseEntity.ok(
	                studentService.registerStudent(request)
	        );
	    }
	
	  
	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
	    @PostMapping("/verify")
	    public ResponseEntity<ApiResponse<Void>> verifyStudent(
	            @Valid @RequestBody StudentVerifyOtpRequest request) {
	
	        return ResponseEntity.ok(
	                studentService.verifyStudent(request)
	        );
	    }
	    
	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
	    @GetMapping
	    public ResponseEntity<Page<StudentResponse>> getStudents(
	            @RequestParam(defaultValue = "0") int page,
	            @RequestParam(defaultValue = "10") int size) {
	
	        return ResponseEntity.ok(
	                studentService.getStudents(page, size)
	        );
	    }
	    
	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
	    @PutMapping("/{id}")
	    public ResponseEntity<ApiResponse<Void>> updateStudent(
	            @PathVariable Long id,
	            @Valid @RequestBody StudentRegistrationRequest request) {

	        return ResponseEntity.ok(
	                studentService.updateStudent(id, request)
	        );
	    }
	    
	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
	    @DeleteMapping("/students/{id}")
	    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {

	        studentService.deleteStudent(id);

	        return ResponseEntity.ok(
	            ApiResponse.<Void>builder()
	                    .status(true)
	                    .message("Student deleted successfully")
	                    .build()
	        );
	    }
	    
	    @GetMapping("/stats/count")
	    public ResponseEntity<?> getStudentCount() {

	        long totalStudents = studentService.getActiveStudentsCount();

	        return ResponseEntity.ok(
	            Map.of("totalStudents", totalStudents)
	        );
	    }
	}