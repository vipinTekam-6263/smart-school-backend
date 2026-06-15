package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.entity.Homework;
import com.dollop.smartschoolbharat.request.HomeworkRequest;
import com.dollop.smartschoolbharat.response.HomeworkDto;

public interface HomeworkService {
	 // ✅ Teacher ke sare homework
	
	 List<HomeworkDto> getHomework();

	
    List<HomeworkDto> getHomeworkByTeacher(Long teacherId);

    // ✅ Pending homework count (dashboard use)
    long getPendingHomeworkCount(Long teacherId);
    HomeworkDto createHomework(HomeworkRequest homeworkRequest);
    
    void submitHomework(Long homeworkId);
    List<HomeworkDto> getHomeworkByTeacherUsername(String username);
    void deleteHomework(Long homeworkId);
}
