package com.dollop.smartschoolbharat.entity;

import com.dollop.smartschoolbharat.enums.SchoolStatus;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
    name = "schools",
    uniqueConstraints = {
        // Unique school code across system
        @UniqueConstraint(name = "uk_school_code", columnNames = "code"),

        // Same district me same naam repeat nahi hoga
        @UniqueConstraint(
            name = "uk_school_name_district",
            columnNames = {"school_name", "district_id"}
        )
    },
    indexes = {
        @Index(name = "idx_school_district", columnList = "district_id"),
        @Index(name = "idx_school_state", columnList = "state_id"),
        @Index(name = "idx_school_code", columnList = "code")
    }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class School extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------------- Basic Info ----------------

    @Column(name = "school_name", nullable = false, length = 150)
    private String schoolName;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 500)
    private String address;

    // ---------------- Relationships ----------------

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "state_id", nullable = false)
    private States state;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "district_id", nullable = false)
    private District district;

    // ---------------- Status ----------------

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SchoolStatus status;


}