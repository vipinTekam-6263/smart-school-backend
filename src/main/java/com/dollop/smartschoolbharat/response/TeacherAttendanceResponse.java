package com.dollop.smartschoolbharat.response;


import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.AttendanceStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherAttendanceResponse {

    private Long id;
    private Long teacherId;
    private String teacherName;
    private Long classId;
    private String className;
    private Long sectionId;
    private String sectionName;
    private Long studentId;
    private String studentName;
    private LocalDate attendanceDate;
    private AttendanceStatus status;  // PRESENT / ABSENT / LEAVE
}