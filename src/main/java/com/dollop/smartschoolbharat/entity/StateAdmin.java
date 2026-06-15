package com.dollop.smartschoolbharat.entity;

import com.dollop.smartschoolbharat.enums.AdminStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
    name = "state_admins",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_state_admin_state", columnNames = "state_id")
    },
    indexes = {
        @Index(name = "idx_state_admin_user", columnList = "user_id"),
        @Index(name = "idx_state_admin_state", columnList = "state_id")
    }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class StateAdmin extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Authentication User
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // State scope
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "state_id", nullable = false)
    private States state;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdminStatus status;
}