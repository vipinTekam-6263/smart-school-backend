package com.dollop.smartschoolbharat.entity;

import com.dollop.smartschoolbharat.enums.AdminStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
    name = "school_admins",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_school_admin_school",
            columnNames = "school_id"
        )
    },
    indexes = {
        @Index(name = "idx_school_admin_school", columnList = "school_id"),
        @Index(name = "idx_school_admin_user", columnList = "user_id")
    }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SchoolAdmin extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdminStatus status;
}