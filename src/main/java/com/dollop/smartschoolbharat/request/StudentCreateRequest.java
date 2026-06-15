package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.Gender;
import com.dollop.smartschoolbharat.enums.StudentStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentCreateRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "School ID is required")
    private Long schoolId;

    @NotNull(message = "Class ID is required")
    private Long classId;
    
    @NotNull(message = "Section ID is required")
    private Long sectionId;

    @NotBlank(message = "Admission number is required")
    @Pattern(
        regexp = "^[A-Za-z0-9-]+$",
        message = "Admission number can contain only letters, numbers and hyphen"
    )
    private String admissionNo;

    @NotBlank(message = "Roll number is required")
    @Pattern(
        regexp = "^[A-Za-z0-9]+$",
        message = "Roll number can contain only letters and numbers"
    )
    private String rollNo;

    @NotNull(message = "Student status is required")
    private StudentStatus status;
    
    private String name;
    private LocalDate dob;
    private Gender gender;

}
