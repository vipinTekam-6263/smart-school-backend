package com.dollop.smartschoolbharat.entity;

import java.time.LocalDateTime;

import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.enums.UserStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name="Temp_user")
@SuperBuilder

public class TempUser extends Auditor {
	@Id
	   @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
     @Column(name="name")
	    private String name;
	    @Column(unique = true)
	    private String email;
	    @Column(nullable = false, unique = true, length = 15)
	    private String mobile;
	    @Column(nullable = false)
	    private String password;
	    @ManyToOne
	    @JoinColumn(name = "state_id", nullable = false)
	    private States state;

	    @ManyToOne
	    @JoinColumn(name = "district_id", nullable = false)
	    private District district;

	    @Enumerated(EnumType.STRING)
     @Column()
	    private RoleType role;

     @Column()
	    @Enumerated(EnumType.STRING)
	    private UserStatus status;
	    private Boolean isOtpVerified;
	    private LocalDateTime otpExpiry;
}
