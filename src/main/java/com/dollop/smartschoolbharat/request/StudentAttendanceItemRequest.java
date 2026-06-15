package com.dollop.smartschoolbharat.request;

import com.dollop.smartschoolbharat.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StudentAttendanceItemRequest {

    @NotNull
    private Long studentClassId;

    @NotNull
    private AttendanceStatus status;

    private String remarks;
}
