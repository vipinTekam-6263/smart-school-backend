package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.AcademicYear;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {
	 // 🔍 Find by year label (2024-25)
    Optional<AcademicYear> findByYear(String year);

    // 🔍 Get active academic year
    Optional<AcademicYear> findByActiveTrue();

    // 🔒 Prevent duplicate year
    boolean existsByYear(String year);
    List<AcademicYear> findBySchool_IdAndActiveTrue(Long schoolId);

}
