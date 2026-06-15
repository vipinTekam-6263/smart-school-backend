package com.dollop.smartschoolbharat.request;

import com.dollop.smartschoolbharat.enums.Gender;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentVerifyOtpRequest {
	
	private String email;
    private String otp; 
   
	
	@NotBlank(message = "Password is required")
    private String password;

    @NotNull(message = "School id is required")
    private Long schoolId;

    @NotNull(message = "Class id is required")
    private Long studentClassId;

    @NotNull(message = "Section id is required")
    private Long sectionId;
    
    @NotNull(message = "Gender is required")
    private Gender gender;
    @NotNull(message = "Academic year id is required")
    private Long academicYearId;
//    @NotNull(message="roll no . is required")
//     private String rollNo;
}
