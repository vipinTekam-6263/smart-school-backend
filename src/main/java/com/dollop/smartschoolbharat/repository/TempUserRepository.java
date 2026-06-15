package com.dollop.smartschoolbharat.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.TempUser;

public interface TempUserRepository extends JpaRepository<TempUser, Long> {
	Optional<TempUser>findByEmailOrMobile(String email , String mobile);

	Page<TempUser> findAllByStatus(String status, Pageable
			pageable);

}
