package com.dollop.smartschoolbharat.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
    name = "districts",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"district_name", "state_id"})
    },
    indexes = {
        @Index(name = "idx_district_state", columnList = "state_id")
    }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class District extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "district_name", nullable = false)
    private String districtName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "state_id", nullable = false)
    private States state;
}
