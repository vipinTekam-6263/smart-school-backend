package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BulkAttendanceRequest {

    @NotNull
    private Long classId;

    @NotNull
    private Long sectionId;

    @NotNull
    private Long academicYearId;

    @NotNull
    private LocalDate attendanceDate;

    @NotNull
    private List<StudentAttendanceItemRequest> students;
}
