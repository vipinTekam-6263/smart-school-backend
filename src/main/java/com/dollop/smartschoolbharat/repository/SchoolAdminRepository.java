package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.SchoolAdmin;

public interface SchoolAdminRepository extends JpaRepository<SchoolAdmin, Long> {
    
    // SchoolAdmin ke liye
    Optional<SchoolAdmin> findByUser_Id(Long userId);
    Optional<SchoolAdmin> findByIdAndIsDeletedFalse(Long id);
    Optional<SchoolAdmin> findByUser_IdAndIsDeletedFalse(Long userId);

    boolean existsBySchool_IdAndIsDeletedFalse(Long schoolId);
    boolean existsByUser_IdAndIsDeletedFalse(Long userId);

    List<SchoolAdmin> findBySchoolAndIsDeletedFalse(School school);

}