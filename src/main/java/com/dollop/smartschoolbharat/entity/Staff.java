package com.dollop.smartschoolbharat.entity;

import com.dollop.smartschoolbharat.enums.StaffStatus;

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
    name = "staff",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_staff_user",
            columnNames = "user_id"
        )
    },
    indexes = {
        @Index(name = "idx_staff_school", columnList = "school_id")
    }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Staff extends Auditor {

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
    @JoinColumn(name = "staff_type_id", nullable = false)
    private StaffType staffType;

    private String designation;
    private String qualification;
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StaffStatus status;
}