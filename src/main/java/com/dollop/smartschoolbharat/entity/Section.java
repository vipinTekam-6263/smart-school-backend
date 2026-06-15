package com.dollop.smartschoolbharat.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
    name = "sections",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"school_id", "class_id", "name"}
    )
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Section extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Section Name: A, B, C
    @Column(nullable = false)
    private String name;

    // Section belongs to one School
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    // Section belongs to one Class
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;
}
