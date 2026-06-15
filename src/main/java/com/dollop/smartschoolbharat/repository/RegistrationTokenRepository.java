package com.dollop.smartschoolbharat.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.RegistrationToken;

public interface RegistrationTokenRepository extends JpaRepository<RegistrationToken, Long> {
	
	 // 🔍 Find registration by email
    Optional<RegistrationToken> findByEmail(String email);

    // 🔍 Find registration by mobile (optional future use)
    Optional<RegistrationToken> findByMobile(String mobile);

    // 🧹 Delete expired tokens
    void deleteByExpiryTimeBefore(LocalDateTime time);

    // 🔎 Check existing pending registration
    boolean existsByEmail(String email);

    boolean existsByMobile(String mobile);
    Optional<RegistrationToken> findTopByEmailOrderByIdDesc(String email);

	void deleteByEmail(String email);

}
