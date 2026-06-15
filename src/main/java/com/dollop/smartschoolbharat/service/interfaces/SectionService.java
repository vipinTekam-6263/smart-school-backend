package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import org.springframework.data.domain.Page;

import com.dollop.smartschoolbharat.request.PaginationRequest;
import com.dollop.smartschoolbharat.request.SectionCreateRequest;
import com.dollop.smartschoolbharat.request.SectionUpdateRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.SectionResponse;

public interface SectionService {
	ApiResponse<Long> createSection(SectionCreateRequest request);
	ApiResponse<Void> updateSection(
            Long sectionId,
            SectionUpdateRequest request,
            Long schoolId
    );
	ApiResponse<Void> deleteSection(
            Long sectionId,
            Long schoolId
    );
	
	ApiResponse<SectionResponse> getSectionById(
            Long sectionId,
            Long schoolId
    );
	
	ApiResponse<Page<SectionResponse>> getSectionsByClass(
            Long classId,
            PaginationRequest request,
            Long schoolId
    );

	List<SectionResponse> getAllSections(Long schoolId);

}
