package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;
import java.util.List;

import com.dollop.smartschoolbharat.enums.AttendanceStatus;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherAttendanceRequest {

	@NotNull(message = "Teacher ID is required")
    private Long teacherId;

    @NotNull(message = "Class ID is required")
    private Long classId;

    @NotNull(message = "Section ID is required")
    private Long sectionId;

    @NotNull(message = "Attendance date is required")
    private LocalDate attendanceDate;

    @NotEmpty(message = "Student IDs are required")
    private List<Long> studentIds;   // list of student IDs

    @NotEmpty(message = "Attendance status list is required")
    private List<AttendanceStatus>  statuses;   // corresponding statuses: PRESENT / ABSENT / LEAVE
}