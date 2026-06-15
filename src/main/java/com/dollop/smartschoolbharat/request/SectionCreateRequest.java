package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SectionCreateRequest {

    @NotBlank(message = "Section name is required")
    private String name;        // A / B / C

    @NotNull(message = "Class id is required")
    private Long classId;

    @NotNull(message = "School id is required")
    private Long schoolId;
}
