package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.States;

public  interface StateRepository extends JpaRepository<States, Long> {
	Optional<States> findBystateName(String stateName);
    Optional<States> findByIdAndIsDeletedFalse(Long request);
	long countByIsDeletedFalse();
	List<States> findByStateNameContainingIgnoreCaseAndIsDeletedFalse(String stateName);
	boolean existsByStateNameIgnoreCaseAndIsDeletedFalse(String stateName);
}
