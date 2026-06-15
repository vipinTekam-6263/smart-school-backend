package com.dollop.smartschoolbharat.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HomeworkDto {
	 private Long id; 
	 private String subject;
	    private String description;
	    private LocalDate dueDate;
	    private long remainingDays;  // ✅ new field add किया
	    
	    private String className;
	    private String sectionName;
	    private String teacherName;
	}

