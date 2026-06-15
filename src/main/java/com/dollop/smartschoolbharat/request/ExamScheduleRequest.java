package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;
import java.time.LocalTime;

import com.dollop.smartschoolbharat.enums.ExamType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExamScheduleRequest {

    @NotNull
    private Long schoolId;

    @NotNull
    private Long classId;

    @NotNull
    private Long sectionId;

    @NotNull
    private Long academicYearId;

    @NotNull
    private ExamType examType;

    @NotNull
    @Size(max = 100)
    private String subject;

    @NotNull
    private LocalDate examDate;

    @NotNull
    private LocalTime startTime;

    @NotNull
    private LocalTime endTime;

    @NotNull
    @Positive
    private Integer maxMarks;

    private Integer passingMarks;
}