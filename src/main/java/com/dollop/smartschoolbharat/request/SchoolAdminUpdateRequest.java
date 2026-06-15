package com.dollop.smartschoolbharat.request;

import com.dollop.smartschoolbharat.enums.AdminStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SchoolAdminUpdateRequest {

    @NotNull(message = "Status is required")
    private AdminStatus status; // ACTIVE / INACTIVE
}
