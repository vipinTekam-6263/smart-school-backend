package com.dollop.smartschoolbharat.request;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StateAdminUpdateRequest {

    private Long id;

    private String name;

    private String email;

    private String mobile;

    private String password;

    private Long stateId;
}