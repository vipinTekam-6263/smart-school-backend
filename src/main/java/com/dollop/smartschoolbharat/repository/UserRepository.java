package com.dollop.smartschoolbharat.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByMobile(String mobile);

 //   Optional<User> findByEmail(String email);

    boolean existsByMobile(String mobile);

    boolean existsByEmail(String email);

	Optional<User> findByEmailOrMobile(String username, String username2);

	Optional<User> findByEmailIgnoreCase(String lowerCase);

	Optional<User> findByEmail(String username);

}
