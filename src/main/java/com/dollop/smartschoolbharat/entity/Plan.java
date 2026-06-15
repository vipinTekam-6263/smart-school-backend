package com.dollop.smartschoolbharat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(name = "plans")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Plan extends Auditor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plan_name", nullable = false)
    private String planName;   // Basic, Pro, Premium

    @Column(nullable = false)
    private Double price;      // 499, 999 etc

    @Column(name = "student_limit", nullable = false)
    private Integer studentLimit;  // 100, 500 etc

    @Column(length = 500)
    private String description;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
