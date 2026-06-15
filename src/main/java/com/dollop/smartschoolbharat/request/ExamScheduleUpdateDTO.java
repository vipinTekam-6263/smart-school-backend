package com.dollop.smartschoolbharat.request;
import java.time.LocalDate;
import java.time.LocalTime;

import com.dollop.smartschoolbharat.enums.ExamType;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExamScheduleUpdateDTO {

	    @NotNull(message = "ID is required")
	    private Long id;

	    private Long schoolId;
	    private Long classId;
	    private Long sectionId;
	    private Long academicYearId;

	    private ExamType examType;

	    @Size(min = 2, max = 100, message = "Subject must be between 2 and 100 characters")
	    private String subject;

	    private LocalDate examDate;
	    private LocalTime startTime;
	    private LocalTime endTime;

	    @Min(value = 1, message = "Max marks must be greater than 0")
	    private Integer maxMarks;

	    @Min(value = 0, message = "Passing marks cannot be negative")
	    private Integer passingMarks;

	    private Boolean isActive;
	    private Boolean marksEntryEnabled;
	    private Boolean resultPublished;

	    // 🔥 Same validations
	    @AssertTrue(message = "End time must be after start time")
	    public boolean isValidTimeRange() {
	        if (startTime == null || endTime == null) return true;
	        return endTime.isAfter(startTime);
	    }

	    @AssertTrue(message = "Passing marks must be less than max marks")
	    public boolean isValidMarks() {
	        if (maxMarks == null || passingMarks == null) return true;
	        return passingMarks < maxMarks;
	    }
	}

