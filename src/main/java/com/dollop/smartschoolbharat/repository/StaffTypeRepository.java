package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.StaffType;

public interface StaffTypeRepository extends JpaRepository<StaffType, Long> {
	
	List<StaffType> findBySchool_IdAndActiveTrue(Long schoolId);

    List<StaffType> findBySchool_Id(Long schoolId);

    Optional<StaffType> findByNameAndSchool_Id(String name, Long schoolId);

    Optional<StaffType> findByName(String name);
}
