package com.dollop.smartschoolbharat.request;

import lombok.Data;

@Data
public class DistrictUpdateRequest {

    private String name;
    private String state;
    private Boolean isActive;
}
