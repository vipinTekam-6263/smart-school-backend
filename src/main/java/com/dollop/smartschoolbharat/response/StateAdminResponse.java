package com.dollop.smartschoolbharat.response;

import com.dollop.smartschoolbharat.enums.AdminStatus;
import com.dollop.smartschoolbharat.enums.RoleType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StateAdminResponse {

    private Long id;                 // state_admin table id

    private String name;             // from user

    private String email;            // from user

    private String mobile;           // from user

    private String stateName;        // from state

    private AdminStatus status;      // from state_admin

    private RoleType role;           // from user
}