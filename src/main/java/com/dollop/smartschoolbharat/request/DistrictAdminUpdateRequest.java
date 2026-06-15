package com.dollop.smartschoolbharat.request;

import com.dollop.smartschoolbharat.enums.AdminStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DistrictAdminUpdateRequest {

	@NotNull(message = "District Admin ID is required")
    private Long id;         

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;      

    @Email(message = "Invalid email format")
    private String email;     

    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile must be 10 digits")
    private String mobile;    
    @Size(min = 6, max = 50, message = "Password must be between 6 and 50 characters")
    private String password;  
    private Long stateId;     

    private Long districtId;
}
