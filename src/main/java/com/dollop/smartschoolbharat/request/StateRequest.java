package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StateRequest {
	@NotBlank(message = "State name is required")
    @Size(min = 2, max = 50, message = "State name must be between 2 to 50 characters")
    private String stateName;

}
