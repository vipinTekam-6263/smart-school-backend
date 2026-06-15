package com.dollop.smartschoolbharat.request;

import com.dollop.smartschoolbharat.enums.SchoolStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolUpdateRequest {

    // optional fields (null = no change)
    private String schoolName;

    private String address;

    private SchoolStatus status;
}
