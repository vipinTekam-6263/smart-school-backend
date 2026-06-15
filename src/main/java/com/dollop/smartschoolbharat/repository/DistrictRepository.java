package com.dollop.smartschoolbharat.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.District;
import com.dollop.smartschoolbharat.entity.States;

public interface DistrictRepository extends JpaRepository<District, Long> {

	Page<District> findByIsDeletedFalse(Pageable pageable);
	
	boolean existsByDistrictNameAndStateAndIsDeleted(String districtName, States state,Boolean isDeleted);

	Optional<District> findByIdAndIsDeletedFalse(Long districtId);
	
	Optional<District> findByDistrictName(String name);

}
