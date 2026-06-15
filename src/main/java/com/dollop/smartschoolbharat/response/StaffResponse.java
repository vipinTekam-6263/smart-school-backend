package com.dollop.smartschoolbharat.response;

import com.dollop.smartschoolbharat.enums.StaffStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StaffResponse {
	 private Long id;

	    private Long userId;
	    private String name;
	    private String email;
	    private String mobile;

	    private Long schoolId;
	    private String schoolName;

	    private Long staffTypeId;
	    private String staffTypeName;

	    private String designation;
	    private String qualification;
	    private String subject;

	    private StaffStatus status;
}
