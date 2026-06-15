package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.request.ExamScheduleRequest;
import com.dollop.smartschoolbharat.response.AcademicYearResponseDTO;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.ExamScheduleResponseDTO;
import com.dollop.smartschoolbharat.entity.ExamSchedule;

public interface ExamScheduleService {

    ApiResponse<Long> createExamSchedule(ExamScheduleRequest request);

    ApiResponse<Void> updateExamSchedule(Long id, ExamScheduleRequest request);

    ApiResponse<List<ExamScheduleResponseDTO>> getSchoolExams(
            Long schoolId,
            Long academicYearId
    );

    ApiResponse<Void> deleteExamSchedule(Long id);
    ApiResponse<List<AcademicYearResponseDTO>> getAllAcademicYears(Long schoolId);
}