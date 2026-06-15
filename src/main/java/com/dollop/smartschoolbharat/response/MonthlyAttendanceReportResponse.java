package com.dollop.smartschoolbharat.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MonthlyAttendanceReportResponse {
	 	private Long totalDays;
	    private Long presentDays;
	    private Long lateDays;
	    private Long halfDays;
	    private Long absentDays;
	    private Long leaveDays;
	    private Double attendancePercentage;

}
