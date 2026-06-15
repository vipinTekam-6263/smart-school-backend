package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.request.TeacherAttendanceRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.TeacherAttendanceResponse;
import com.dollop.smartschoolbharat.service.interfaces.TeacherAttendanceService;
@RestController
@RequestMapping("api/teacher-attendance")
public class TeacherAttendanceController {
	 @Autowired
	    private TeacherAttendanceService attendanceService;

	    @PostMapping("/mark")
	    public ResponseEntity<ApiResponse<List<TeacherAttendanceResponse>>> markAttendance(
	            @RequestBody TeacherAttendanceRequest request) {
	    	ApiResponse<List<TeacherAttendanceResponse>>response = attendanceService.markAttendance(request);
	        return ResponseEntity.ok(response);
	    }

	    @PutMapping("/update")
	    public ResponseEntity<ApiResponse<TeacherAttendanceResponse>> updateAttendance(
	            @RequestParam Long attendanceId,
	            @RequestBody TeacherAttendanceRequest request) {
	        ApiResponse<TeacherAttendanceResponse> response = attendanceService.updateAttendance(attendanceId, request);
	        return ResponseEntity.ok(response);
	    }

	    @DeleteMapping("/delete")
	    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@RequestParam Long attendanceId) {
	        ApiResponse<Void> response = attendanceService.deleteAttendance(attendanceId);
	        return ResponseEntity.ok(response);
	    }

	    @GetMapping("/list")
	    public ResponseEntity<ApiResponse<List<TeacherAttendanceResponse>>> getAttendanceByClass(
	            @RequestParam Long classId,
	            @RequestParam Long sectionId,
	            Pageable pageable) {
	        ApiResponse<List<TeacherAttendanceResponse>> response = attendanceService.getAttendanceByClass(classId, sectionId, pageable);
	        return ResponseEntity.ok(response);
	    }
}
