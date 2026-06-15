package com.dollop.smartschoolbharat.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StudentMiniResponseDto {

    private Long studentId;
    private String studentName;
    private String admissionNo;
    private String className;
    private String sectionName;
    private String rollNo;
}