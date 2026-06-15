package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.request.MarksEntryRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.entity.Marks;

public interface MarksService {

    ApiResponse<Long> enterMarks(MarksEntryRequest request);

    ApiResponse<Void> updateMarks(Long marksId, MarksEntryRequest request);

    ApiResponse<List<Marks>> getStudentMarks(
            Long studentId,
            Long academicYearId
    );

    ApiResponse<Void> deleteMarks(Long marksId);
    
    ApiResponse<Void> publishResult(Long examScheduleId, Long schoolId);
    
    ApiResponse<Void> enableMarksEntry(Long examScheduleId, Long schoolId);
    
    ApiResponse<List<Marks>> getParentPublishedResults(
            Long studentId,
            Long academicYearId
    );
}