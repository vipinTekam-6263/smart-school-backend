package com.dollop.smartschoolbharat.response;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExamDto {

    private String subject;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private Integer maxMarks;
}
