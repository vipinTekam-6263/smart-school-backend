package com.dollop.smartschoolbharat.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MarksDto {
	 private Long id;
	    private String subjectName;
	    private Integer marksObtained;
	    private Integer maxMarks;
}
