package com.dollop.smartschoolbharat.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.dollop.smartschoolbharat.enums.RoleType;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "registration_tokens",
    indexes = {
        @Index(name = "idx_reg_email", columnList = "email"),
        @Index(name = "idx_reg_mobile", columnList = "mobile")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String mobile;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleType role;

    @Column(name = "state_id",nullable=true)
    private Long stateId;

    @Column(name = "district_id",nullable=true)
    private Long districtId;

    @Column(name = "school_id",nullable=true)
    private Long schoolId;

    @Column(nullable = false)
    private String otpHash;

    @Column(nullable = false)
    private LocalDateTime expiryTime;

    @Column(nullable = false)
    private int attemptCount;

    @Column(nullable = false)
    private boolean verified;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_type_id", nullable = true)
    private StaffType staffType;

    public boolean isExpired() {
        return expiryTime.isBefore(LocalDateTime.now(ZoneOffset.UTC));
    }
}