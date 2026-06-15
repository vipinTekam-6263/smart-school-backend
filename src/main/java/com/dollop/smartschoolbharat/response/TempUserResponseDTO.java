package com.dollop.smartschoolbharat.response;

import com.dollop.smartschoolbharat.enums.RoleType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TempUserResponseDTO {
	private Long id;
    private String email;
    private String mobile;
    private RoleType role ;      
    private String status; 
    private String otp;

}
