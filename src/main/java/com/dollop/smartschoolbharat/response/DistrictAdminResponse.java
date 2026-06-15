package com.dollop.smartschoolbharat.response;

import java.time.LocalDateTime;

import com.dollop.smartschoolbharat.enums.AdminStatus;
import com.dollop.smartschoolbharat.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistrictAdminResponse {

	private Long id;
    private String name;
    private String mobile;
    private String email;
    private RoleType role;
    private AdminStatus status;
    private String stateName;
    private String districtName;


    // Auditing info (optional)
    private Boolean isActive;
    private Boolean isDeleted;
 

       private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
