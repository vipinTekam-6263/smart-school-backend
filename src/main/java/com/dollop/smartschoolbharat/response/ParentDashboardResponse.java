package com.dollop.smartschoolbharat.response;
import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParentDashboardResponse {

    //  Student Info
    private String studentName;
    private String className;
    private String sectionName;
    private String rollNo;

    //  Attendance Summary
    private Long totalDays;
    private Long presentDays;
    private Long absentDays;
    private Double attendancePercentage;

    // 📚 Homework
    private List<HomeworkDto> homeworks;

    // 📝 Exams
    private List<ExamDto> exams;
    private String upcomingExamName;
    private LocalDate  upcomingExamDate;

    // 🎯 Marks (Result)
    private List<MarksDto> results;
    private Integer totalSubjects;
    private Double averageMarks;
  
    // 📢 Notices
    private List<NoticeResponse> notices;
    private String latestNoticeTitle;
}