package com.dollop.smartschoolbharat.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(Include.NON_NULL)
public class DashboardDto {
    private long totalState;
    private long totalDistrict;
    private long totalSchool;
    private long revenue;
    private long activeUser;
    private long totalTeacher;
    private long totalStudent;

}
