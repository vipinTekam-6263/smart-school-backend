package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DistrictAdminCreateRequest {

    @NotNull(message = "User id is required")
    private Long userId;

    @NotNull(message = "District id is required")
    private Long districtId;

    // optional but recommended (agar system se auto-generate nahi ho raha)
    @NotBlank(message = "Admin code is required")
    private String adminCode;
}
