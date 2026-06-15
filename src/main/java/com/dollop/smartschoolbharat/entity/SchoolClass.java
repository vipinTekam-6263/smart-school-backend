package com.dollop.smartschoolbharat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
        name = "school_classes",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"school_id", "name"}
        )
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SchoolClass extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Class name (1,2,3...12)
    @Column(nullable = false)
    private String name;

    // 🔗 Proper relation
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;
    
    
    @Column(nullable = false)
    private Boolean isActive = true;
}
