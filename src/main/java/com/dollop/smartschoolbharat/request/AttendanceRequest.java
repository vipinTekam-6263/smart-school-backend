package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.AttendanceStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AttendanceRequest {

    @NotNull
    private Long studentClassId;

    @NotNull
    private LocalDate attendanceDate;

    @NotNull
    private AttendanceStatus status;

    private String remarks;
}