package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.dollop.smartschoolbharat.request.TeacherAttendanceRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.TeacherAttendanceResponse;

public interface TeacherAttendanceService {
	ApiResponse<List<TeacherAttendanceResponse>> markAttendance(TeacherAttendanceRequest request);
    ApiResponse<List<TeacherAttendanceResponse>> getAttendanceByClass(Long classId, Long sectionId, Pageable pageable);

    ApiResponse<Void> deleteAttendance(Long attendanceId);

    ApiResponse<TeacherAttendanceResponse> updateAttendance(Long attendanceId, TeacherAttendanceRequest request);
}