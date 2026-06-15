package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.Gender;
import com.dollop.smartschoolbharat.enums.StudentStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentUpdateRequest {
	

    // personal (optional)
    private String name;
    private LocalDate dob;
    private String rollNo;
    
    @NotNull(message = "Gender is required")
    private Gender gender;


    // academic / status
    private StudentStatus status;
    private Long sectionId;   // if section change allowed

}
