package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MarksEntryRequest {

    @NotNull(message = "School ID is required")
    private Long schoolId;

    @NotNull(message = "Academic Year ID is required")
    private Long academicYearId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Exam Schedule ID is required")
    private Long examScheduleId;

    @Positive(message = "Marks must be positive")
    private Integer marksObtained;

    @NotNull(message = "Absent status is required")
    private Boolean isAbsent;

    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    private String remarks;
}