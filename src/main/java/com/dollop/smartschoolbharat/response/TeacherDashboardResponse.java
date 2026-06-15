package com.dollop.smartschoolbharat.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TeacherDashboardResponse {
	// 👨‍🏫 Teacher Info
    private String teacherName;

    // 📚 Assigned Classes
    private List<ClassDto> classes;

    // 📊 Today Attendance Summary
    private Long totalStudents;
    private Long presentStudents;
    private Long absentStudents;

    // 📚 Pending Homework Count
    private Long pendingHomework;

    // 📆 Today Schedule (Exams / Classes)
    private List<ScheduleDto> todaySchedule;

    // 📢 Notices
    private List<NoticeResponse> notices;
}
