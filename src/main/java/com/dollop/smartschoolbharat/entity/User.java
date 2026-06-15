package com.dollop.smartschoolbharat.entity;

import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.enums.UserStatus;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
    name = "users",
    indexes = {
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_mobile", columnList = "mobile")
    }
)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class User extends Auditor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------------- BASIC INFO ----------------

    @Column(nullable = false)
    private String name;

    @Column(name = "username", unique = true)
    private String userName;

    @Column(nullable = false, unique = true, length = 15)
    private String mobile;

    @Column(unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // ---------------- STATUS ----------------

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;   // ACTIVE / INACTIVE

    // ---------------- ROLE ----------------

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleType role;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "school_id", nullable = true) // 👈 optional
    private School school;
}
