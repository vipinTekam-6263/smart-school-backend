package com.dollop.smartschoolbharat.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ParentResponseDTO {
	private Long parentId;

    private Long userId;
    private String name;
    private String email;
    private String mobile;

    private String occupation;
    private String address;

    private String role;     // PARENT
    private String status;
}
