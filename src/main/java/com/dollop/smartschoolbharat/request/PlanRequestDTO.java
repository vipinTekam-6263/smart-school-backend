package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PlanRequestDTO {
	@NotNull
	 private String planName;

	    private Double price;

	    private Integer studentLimit;

	    private String description;

	    private Boolean isActive;
}
