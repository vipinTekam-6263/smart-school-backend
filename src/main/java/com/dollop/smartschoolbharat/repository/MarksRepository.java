package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.Marks;

public interface MarksRepository extends JpaRepository<Marks, Long> {

    // Prevent duplicate entry
    boolean existsByStudent_IdAndExamSchedule_IdAndIsDeletedFalse(
            Long studentId,
            Long examScheduleId
    );

    // Get single marks record
    Optional<Marks> findByStudent_IdAndExamSchedule_IdAndIsDeletedFalse(
            Long studentId,
            Long examScheduleId
    );

    // Get all marks of a student (year wise)
    List<Marks> findByStudent_IdAndAcademicYear_IdAndIsDeletedFalse(
            Long studentId,
            Long academicYearId
    );

    // Get marks by exam schedule
    List<Marks> findByExamSchedule_IdAndIsDeletedFalse(Long examScheduleId);

    Optional<Marks> findByIdAndIsDeletedFalse(Long id);
    
    List<Marks> findByStudent_IdAndAcademicYear_IdAndExamSchedule_ResultPublishedTrueAndIsDeletedFalse(
            Long studentId,
            Long academicYearId
    );
    
    List<Marks> findByStudentId(Long studentId);
}