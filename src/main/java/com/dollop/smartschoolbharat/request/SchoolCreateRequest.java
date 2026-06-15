package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolCreateRequest {

    @NotBlank(message = "School name is required")
    @Size(max = 100, message = "School name can have maximum 100 characters")
    private String schoolName;

    @NotBlank(message = "School code is required")
    @Size(max = 20, message = "School code can have maximum 20 characters")
    private String code;

    @NotNull(message = "District id is required")
    private Long districtId;

    @NotBlank(message = "Address is required")
    @Size(max = 250, message = "Address can have maximum 250 characters")
    private String address;
}
