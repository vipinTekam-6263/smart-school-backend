package com.dollop.smartschoolbharat.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PlanResponseDTO {
	 private Long id;

	    private String planName;

	    private Double price;

	    private Integer studentLimit;

	    private String description;

	    private Boolean isActive;
}
