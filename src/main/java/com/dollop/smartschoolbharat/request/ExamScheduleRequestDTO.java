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

public class ExamScheduleRequestDTO {

	    @NotNull(message = "School ID is required")
	    private Long schoolId;

	    @NotNull(message = "Class ID is required")
	    private Long classId;

	    @NotNull(message = "Section ID is required")
	    private Long sectionId;

	    @NotNull(message = "Academic Year ID is required")
	    private Long academicYearId;

	    @NotNull(message = "Exam type is required")
	    private ExamType examType;

	    @NotBlank(message = "Subject is required")
	    @Size(min = 2, max = 100, message = "Subject must be between 2 and 100 characters")
	    private String subject;

	    @NotNull(message = "Exam date is required")
	    @FutureOrPresent(message = "Exam date cannot be in the past")
	    private LocalDate examDate;

	    @NotNull(message = "Start time is required")
	    private LocalTime startTime;

	    @NotNull(message = "End time is required")
	    private LocalTime endTime;

	    @NotNull(message = "Max marks is required")
	    @Min(value = 1, message = "Max marks must be greater than 0")
	    private Integer maxMarks;

	    @Min(value = 0, message = "Passing marks cannot be negative")
	    private Integer passingMarks;

	    private Boolean isActive = true;

	    private Boolean marksEntryEnabled = false;

	    private Boolean resultPublished = false;

	    // 🔥 Custom Validation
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

