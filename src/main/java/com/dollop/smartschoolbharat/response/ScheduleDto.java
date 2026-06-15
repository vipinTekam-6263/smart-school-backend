package com.dollop.smartschoolbharat.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ScheduleDto {
	 private String subject;
	    private String startTime;
	    private String endTime;
}
