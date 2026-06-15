package com.dollop.smartschoolbharat.request;

import com.dollop.smartschoolbharat.enums.Gender;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentRegistrationRequest {
	
	// USER info
	@NotBlank(message = "Name is required")
	private String name;

	@Email(message = "Invalid email")
	private String email;
	    
    @NotBlank
    @Pattern(regexp = "^[6-9][0-9]{9}$")
    private String mobile;
    
    @NotBlank(message = "Password is required")
    private String password;

    @NotNull(message = "School id is required")
    private Long schoolId;

    @NotBlank(message = "Class is required")
    private String studentClass;

    @NotBlank(message = "Section is required")
    private String section;

    

}
