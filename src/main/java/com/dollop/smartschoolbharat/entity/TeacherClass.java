package com.dollop.smartschoolbharat.entity;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(
    name = "teacher_classes",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {
            "teacher_id",
            "section_id",
            "academic_year_id"
        }
    )
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TeacherClass extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;   // 🔥 IMPORTANT

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private Boolean active = true;
}