package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class DistrictRegistrationRequest {
	@NotBlank(message = "District name is required")
    private String districtName;

    @NotNull
//    @Size(min = 1, max = 50, message = "State name must be between 2 to 50 characters")
    private Long stateId;
	

}
