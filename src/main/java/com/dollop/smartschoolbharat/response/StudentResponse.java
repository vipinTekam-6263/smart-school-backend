package com.dollop.smartschoolbharat.response;

import java.time.LocalDate;


import com.dollop.smartschoolbharat.enums.Gender;
import com.dollop.smartschoolbharat.enums.StudentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {

    private Long id;

    // student basic info
    private String name;
    private String admissionNo;
    private LocalDate dob;
    private Gender gender;
    private Long sectionId;
    private Long schoolId;
    private String rollNo;

    // status
    private StudentStatus status;

    // user info (limited & safe)
    private Long userId;
    private String email;
    private String mobile;
    private String studentClass;   // 🔥 ADD THIS
    private String section; 
}
