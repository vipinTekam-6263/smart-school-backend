package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.AttendanceStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AttendanceMarkRequest {

	  @NotNull(message = "StudentId is required")
	    private Long studentId;

	    @NotNull(message = "StudentClassId is required")
	    private Long studentClassId;

	    @NotNull(message = "SectionId is required")
	    private Long sectionId;

	    @NotNull(message = "Attendance date is required")
	    private LocalDate attendanceDate;

	    @NotNull(message = "Attendance status is required")
	    private AttendanceStatus status;

	    @Size(max = 255)
	    private String remarks;
}