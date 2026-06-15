package com.dollop.smartschoolbharat.request;


import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.enums.UserStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserRegistrationRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    @NotBlank(message = "Mobile number is required")
    @Pattern(
        regexp = "^[6-9][0-9]{9}$",
        message = "Mobile number must be a valid 10-digit Indian number"
    )
    private String mobile;

    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters")
    private String password;

    // -------- STATUS --------

    @NotNull(message = "User status is required")
    private UserStatus status;   

    // -------- ROLE --------

    @NotNull(message = "Role is required")
    private RoleType role;       // USER / SCHOOL_ADMIN / DISTRICT_ADMIN / SUPER_ADMIN

}
