package com.dollop.smartschoolbharat.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.dollop.smartschoolbharat.enums.OtpType;
import com.dollop.smartschoolbharat.enums.RoleType;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="otp_tab")
public class Otp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String otpHash;

    @Column(name="mobile_number")
    private String mobileNumber;

    @Enumerated(EnumType.STRING)
    private RoleType role;

    @Column(name = "expiration_time")
    private LocalDateTime expiryTime;

    @Column(name="otp_used")
    private Boolean isOtpUsed;

    @Enumerated(EnumType.STRING)
    @Column(name="otp_type")
    private OtpType otpType;

    public boolean isExpired() {
        return expiryTime.isBefore(LocalDateTime.now(ZoneOffset.UTC));
    }
}