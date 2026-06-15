package com.dollop.smartschoolbharat.response;

import java.time.LocalDate;
import java.time.LocalTime;

import com.dollop.smartschoolbharat.enums.ExamType;

import lombok.*;
import lombok.experimental.SuperBuilder;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamScheduleResponseDTO {

	    private Long id;

	    private Long schoolId;
	    private String schoolName;

	    private Long classId;
	    private String className;

	    private Long sectionId;
	    private String sectionName;

	    private Long academicYearId;
	    private String academicYearName;

	    private ExamType examType;

	    private String subject;

	    private LocalDate examDate;

	    private LocalTime startTime;
	    private LocalTime endTime;

	    private Integer maxMarks;
	    private Integer passingMarks;

	    private Boolean isActive;
	    private Boolean marksEntryEnabled;
	    private Boolean resultPublished;

	    private Long createdBy;
	    private Long updatedBy;
	}

