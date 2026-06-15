package com.dollop.smartschoolbharat.response;

import com.dollop.smartschoolbharat.enums.SchoolStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolResponse {

    private Long id;

    // school basic info
    private String schoolName;
    private String code;
    private String address;

    // district info (minimal, safe)
    private Long districtId;

    // status
    private SchoolStatus status;
}
