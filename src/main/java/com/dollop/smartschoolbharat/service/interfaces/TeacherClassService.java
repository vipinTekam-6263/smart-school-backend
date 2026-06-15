package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.entity.TeacherClass;
import com.dollop.smartschoolbharat.request.TeacherClassAssignRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.TeacherClassResponse;

public interface TeacherClassService {
	 // Assign teacher to class-section-subject
	 ApiResponse<TeacherClassResponse> assignTeacherToClass(
	            TeacherClassAssignRequest request
	    );

    // Get all classes of a teacher (year wise)
    ApiResponse<List<TeacherClassResponse>> getTeacherClasses(
            Long teacherId,
            Long academicYearId
    );

    // Remove / deactivate mapping
    ApiResponse<Void> removeTeacherFromClass(Long teacherClassId);

}
