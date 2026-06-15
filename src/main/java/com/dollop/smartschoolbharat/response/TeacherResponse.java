package com.dollop.smartschoolbharat.response;

import com.dollop.smartschoolbharat.enums.TeacherStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherResponse {

    private Long id;

    // from USER entity
    private String name;
    private String email;
    private String mobile;
    private Long schoolId;


    // from TEACHER entity
    private String designation;
    private String qualification;
    private String subject;
    private TeacherStatus status;
}
