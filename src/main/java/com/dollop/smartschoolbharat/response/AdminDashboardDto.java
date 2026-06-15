package com.dollop.smartschoolbharat.response;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDto {
	@Min(value = 0, message = "Total students cannot be negative")
    private long totalStudents;

    @Min(value = 0, message = "Total teachers cannot be negative")
    private long totalTeachers;

    @Min(value = 0, message = "Attendance count cannot be negative")
    private long totalAttendanceToday;

    @Min(value = 0, message = "Present count cannot be negative")
    private long presentToday;

    @Min(value = 0, message = "Absent count cannot be negative")
    private long absentToday;

    @Min(value = 0, message = "Pending homework cannot be negative")
    private long pendingHomework;

    @Min(value = 0, message = "Active notices cannot be negative")
    private long activeNotices;
}
