package com.dollop.smartschoolbharat.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class attendanceresponceDto {

    private Long id;
    private LocalDate attendanceDate;
    private String status;
    private String remarks;
    private Long studentId;
    private Long studentClassId;

    // 🔥 ADD THIS (IMPORTANT)
    private String studentName;
    private String rollNumber;
}