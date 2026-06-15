package com.dollop.smartschoolbharat.entity;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.Gender;
import com.dollop.smartschoolbharat.enums.StudentStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
    name = "students",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_admission_no",
                columnNames = "admission_no"),
        @UniqueConstraint(name = "uk_student_section_roll",
                columnNames = {"section_id", "roll_no"})
    },
    indexes = {
        @Index(name = "idx_student_school", columnList = "school_id"),
        @Index(name = "idx_student_section", columnList = "section_id"),
        @Index(name = "idx_student_class", columnList = "student_class_id")
    	}
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Student extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 👤 User mapping
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // 🏫 School
    @ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    // 📚 CLASS (FIXED: now using SchoolClass)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_class_id", nullable = false)
    private SchoolClass schoolClass;

    // 📘 Section
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    // 🎓 Admission Number
    @Column(name = "admission_no", nullable = false, updatable = false)
    private String admissionNo;

    // 🎯 Roll Number
    @Column(name = "roll_no", nullable = false)
    private String rollNo;

    // 🎂 DOB
    private LocalDate dob;

    // ⚧ Gender
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    // 📌 Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StudentStatus status;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", nullable = true)
    private Parent parent;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;
}