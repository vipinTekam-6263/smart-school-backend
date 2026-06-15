package com.dollop.smartschoolbharat.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StaffTypeResponse {
	private Long id;
    private String name;
    private Long schoolId;
    private String schoolName;
    private Boolean active;
}
