package com.dollop.smartschoolbharat.repository;

import java.util.Optional;


import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.Parent;
import com.dollop.smartschoolbharat.entity.User;

public interface ParentRepository extends JpaRepository<Parent, Long> {
	Optional<Parent> findByUser_IdAndIsDeletedFalse(Long userId);

    Optional<Parent> findByIdAndIsDeletedFalse(Long id);

    Optional<Parent> findByUser(User user);
}
