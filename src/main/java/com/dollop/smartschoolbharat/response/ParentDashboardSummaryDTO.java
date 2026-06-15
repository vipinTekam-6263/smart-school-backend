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
public class ParentDashboardSummaryDTO {

    // 👨‍👩‍👧 Multiple Students
    private List<StudentMiniResponseDto> students;

    // 📊 Attendance Info (overall ya selected student)
    private Double attendancePercentage;
    private Integer presentDays;
    private Integer absentDays;

    // 📚 Homework Info
    private Integer homeworkCount;
    private Integer pendingHomeworkCount;

    // 📢 Notice Info
    private Integer noticeCount;
    private List<NoticeResponse> latestNotices;

    // 📝 Exam Info
    private List<ExamDto> upcomingExams;
}