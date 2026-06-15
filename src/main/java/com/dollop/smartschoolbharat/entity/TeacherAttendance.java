package com.dollop.smartschoolbharat.entity;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.AttendanceStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
        name = "teacher_attendance",
        indexes = {
                @Index(name = "idx_attendance_class_section_date", columnList = "class_id, section_id, attendance_date")
        }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TeacherAttendance {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    // 🔗 Teacher
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "teacher_id", nullable = false)
	    private Teacher teacher;

	    // 🔗 Class
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "class_id", nullable = false)
	    private SchoolClass schoolClass;

	    // 🔗 Section
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "section_id", nullable = false)
	    private Section section;

	    // 🔗 Student
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "student_id", nullable = false)
	    private Student student;

	    @Column(name = "attendance_date", nullable = false)
	    private LocalDate attendanceDate;

	    @Column(nullable = false)
	    @Enumerated(EnumType.STRING)
	    private AttendanceStatus status;  // PRESENT / ABSENT / LEAVE / etc

	    private Boolean isActive = true;
}
