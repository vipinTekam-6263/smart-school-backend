package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaffTypeRequest {
	 @NotBlank(message = "Name is required")
	    private String name;

	    @NotNull(message = "School id is required")
	    private Long schoolId;

	    private Boolean active = true;
}
