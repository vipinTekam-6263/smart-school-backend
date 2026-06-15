package com.dollop.smartschoolbharat.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import com.dollop.smartschoolbharat.enums.ExamType;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
        name = "exam_schedules",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {
                        "school_id",
                        "class_id",
                        "section_id",
                        "subject",
                        "exam_date",
                        "academic_year_id"
                }
        ),
        indexes = {
                @Index(name = "idx_exam_school", columnList = "school_id"),
                @Index(name = "idx_exam_date", columnList = "exam_date"),
                @Index(name = "idx_exam_academic_year", columnList = "academic_year_id")
        }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ExamSchedule extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔐 School Isolation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    // 📚 Class
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    // 📖 Section
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    // 📆 Academic Year
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    // 📝 Exam Type (MIDTERM, FINAL, UNIT_TEST etc.)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExamType examType;

    // 📘 Subject (Later you can convert to Subject entity)
    @Column(nullable = false, length = 100)
    private String subject;

    // 📅 Date
    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;

    // ⏰ Timing
    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    // 🎯 Marks Structure
    @Column(nullable = false)
    private Integer maxMarks;

    private Integer passingMarks;

    // Active / Inactive
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @Builder.Default
    @Column(nullable = false)
    private Boolean marksEntryEnabled = false;
    
    @Builder.Default
    @Column(nullable = false)
    private Boolean resultPublished = false;
}