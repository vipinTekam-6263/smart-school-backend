package com.dollop.smartschoolbharat.service.interfaces;

import com.dollop.smartschoolbharat.entity.StudentClass;
import com.dollop.smartschoolbharat.response.ApiResponse;

public interface StudentClassService {

    ApiResponse<Long> assignStudentToClass(
            Long studentId,
            Long schoolId,
            Long classId,
            Long sectionId,
            Long academicYearId
    );

    ApiResponse<StudentClass> getCurrentClassOfStudent(Long studentId);
}
