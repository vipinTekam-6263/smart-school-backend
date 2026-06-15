package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherClassAssignRequest {

    // 👨‍🏫 Teacher
    @NotNull(message = "Teacher ID is required")
    private Long teacherId;

    // 🏫 Class mapping
    @NotNull(message = "Class ID is required")
    private Long classId;
    
    @NotNull(message = "School ID is required")
    private Long schoolId;

    @NotNull(message = "Section ID is required")
    private Long sectionId;

    // 📘 Subject is COMPULSORY
    @NotBlank(message = "Subject is required")
    private String subject;

    // 📅 Academic Year
    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;
}
