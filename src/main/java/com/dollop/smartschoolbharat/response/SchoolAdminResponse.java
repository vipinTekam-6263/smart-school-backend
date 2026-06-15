package com.dollop.smartschoolbharat.response;

import com.dollop.smartschoolbharat.enums.AdminStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SchoolAdminResponse {

    private Long id;

    // user info
    private Long userId;
    private String name;
    private String email;
    private String mobile;

    // school info
    private Long schoolId;

    // status
    private AdminStatus status;
}
