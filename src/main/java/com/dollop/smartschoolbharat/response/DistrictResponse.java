package com.dollop.smartschoolbharat.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DistrictResponse {

	private Long id;
    private String districtName;
    private Long stateId;
    private String stateName;
}
