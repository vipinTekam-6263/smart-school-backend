package com.dollop.smartschoolbharat.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectionResponse {

    private Long id;

    // section info
    private String name;     // A / B / C
    private Long classId;

    // optional (future use / debugging)
    private Long schoolId;
}
