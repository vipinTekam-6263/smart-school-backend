package com.dollop.smartschoolbharat.request;

import lombok.Data;

@Data
public class SectionUpdateRequest {

    // only updatable field
    private String name;   // A / B / C
}
