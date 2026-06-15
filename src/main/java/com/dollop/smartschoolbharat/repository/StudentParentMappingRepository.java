package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.StudentParentMapping;

public interface StudentParentMappingRepository
        extends JpaRepository<StudentParentMapping, Long> {

    boolean existsByStudent_IdAndParent_IdAndIsDeletedFalse(
            Long studentId,
            Long parentId
    );

    List<StudentParentMapping> findByParent_IdAndIsDeletedFalse(Long parentId);

    List<StudentParentMapping> findByStudent_IdAndIsDeletedFalse(Long studentId);

    Optional<StudentParentMapping> findByIdAndIsDeletedFalse(Long id);
}