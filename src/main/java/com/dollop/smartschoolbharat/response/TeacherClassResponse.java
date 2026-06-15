package com.dollop.smartschoolbharat.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherClassResponse {
	private Long id;
    private Long teacherId;
    private Long classId;
    private Long sectionId;
    private String subject;
    private Long academicYearId;

}
