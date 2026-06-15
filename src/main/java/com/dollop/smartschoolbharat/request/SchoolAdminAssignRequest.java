package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SchoolAdminAssignRequest {

    @NotNull(message = "User id is required")
    private Long userId;

    @NotNull(message = "School id is required")
    private Long schoolId;
}
