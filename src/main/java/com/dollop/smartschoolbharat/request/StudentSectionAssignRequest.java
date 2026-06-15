package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StudentSectionAssignRequest {

    @NotNull
    private Long studentId;

    @NotNull
    private Long sectionId;
}
