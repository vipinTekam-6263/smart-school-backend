package com.dollop.smartschoolbharat.entity;

import java.util.List;

import com.dollop.smartschoolbharat.enums.StaffStatus;
import com.dollop.smartschoolbharat.enums.TeacherStatus;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
    name = "teachers",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_teacher_user",
            columnNames = "user_id"
        )
    },
    indexes = {
        @Index(name = "idx_teacher_school", columnList = "school_id")
    }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Teacher extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id")
    private Section section;

    private String designation;
    private String qualification;
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeacherStatus status;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_type_id", nullable = false)
    private StaffType staffType;
    
    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Homework> homeworks;
}