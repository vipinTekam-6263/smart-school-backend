package com.dollop.smartschoolbharat.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaginationRequest {
	@NotNull(message = "Page number is required")
	@Min(value = 1, message = "Page number must be 0 or greater")
	private Integer pageNumber;

	@NotNull(message = "Page size is required")
	@Min(value = 1, message = "Page size must be at least 1")
	private Integer pageSize;
	
	private String sortBy;

}
