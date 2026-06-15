package com.dollop.smartschoolbharat.response;

import com.dollop.smartschoolbharat.enums.RoleType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class varifyOtpResponse {
	 private String token;   // JWT token
	    private RoleType role;    // User role: SUPERADMIN, STATEADMIN etc.
	    private Long schoolId;
	   // private String username;
}
