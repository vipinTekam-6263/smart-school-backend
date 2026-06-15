package com.dollop.smartschoolbharat.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.dollop.smartschoolbharat.entity.District;
import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.enums.SchoolStatus;

import org.springframework.data.repository.query.Param;

public interface SchoolRepository extends JpaRepository<School, Long> {

    // prevent duplicate school code
    boolean existsByCode(String code);

    // prevent duplicate school name inside same district
    boolean existsBySchoolNameAndDistrict_IdAndIsDeletedFalse(
            String schoolName,
            Long districtId
    );

    Optional<School> findByIdAndDistrict(Long id, District district);

    Optional<School> findByCodeAndIsDeletedFalse(String code);

    Optional<School> findByIdAndIsDeletedFalse(Long id);

    Page<School> findByDistrict_IdAndIsDeletedFalse(
            Long districtId,
            Pageable pageable
    );

    Page<School> findByDistrict_IdAndStatusAndIsDeletedFalse(
            Long districtId,
            SchoolStatus status,
            Pageable pageable
    );
    
    
    @Query("SELECT s FROM School s WHERE s.id = :id AND (s.isDeleted = false OR s.isDeleted IS NULL)")
    Optional<School> findByIdAndNotDeleted(@Param("id") Long id);

	long countByIsDeletedFalse();
}