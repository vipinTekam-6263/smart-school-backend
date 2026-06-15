package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.entity.StudentParentMapping;
import com.dollop.smartschoolbharat.response.ApiResponse;

public interface StudentParentMappingService {

    ApiResponse<Long> linkParentToStudent(
            Long parentId,
            Long studentId,
            String relation
    );

    ApiResponse<List<StudentParentMapping>> getChildrenOfParent(Long parentId);

    ApiResponse<Void> unlinkParent(Long mappingId);
}