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
public class StaffRequest {
	@NotNull(message = "User id is required")
    private Long userId;

    @NotNull(message = "School id is required")
    private Long schoolId;

    @NotNull(message = "Staff type id is required")
    private Long staffTypeId;

    private String designation;

    private String qualification;

    private String subject;
}
