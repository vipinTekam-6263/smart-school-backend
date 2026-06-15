package com.dollop.smartschoolbharat.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.SchoolClass;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {
	  boolean existsBySchool_IdAndName(Long schoolId, String name);

	    List<SchoolClass> findBySchool_Id(Long schoolId);
	    List<SchoolClass> findBySchool_IdAndIsDeletedFalse(Long schoolId);
}
