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
public class TeacherDashboardResponseDto {
	private String teacherName;
	private String schoolName;
	private String sectionName;

	private List<HomeworkDto> homeworkList;
	private List<ExamDto> examList;
	private List<NoticeResponse> noticeList;

	private List<attendanceresponceDto> attendanceList;
}
