package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.TeacherClass;

public interface TeacherClassRepository extends JpaRepository<TeacherClass, Long> {

    // 🔹 Prevent duplicate assignment (Soft Delete Safe)
    boolean existsByTeacher_IdAndSchoolClass_IdAndSection_IdAndSubjectAndAcademicYear_IdAndIsDeletedFalse(
            Long teacherId,
            Long classId,
            Long sectionId,
            String subject,
            Long academicYearId
    );

    // 🔹 Get teacher assignments (year-wise, active only)
    List<TeacherClass> findByTeacher_IdAndAcademicYear_IdAndIsDeletedFalse(
            Long teacherId,
            Long academicYearId
    );

    // 🔹 Get teachers teaching specific subject
    List<TeacherClass> findBySchoolClass_IdAndSection_IdAndSubjectAndAcademicYear_IdAndIsDeletedFalse(
            Long classId,
            Long sectionId,
            String subject,
            Long academicYearId
    );

    // 🔹 Find single mapping (safe)
    Optional<TeacherClass> findByTeacher_IdAndSchoolClass_IdAndSection_IdAndSubjectAndAcademicYear_IdAndIsDeletedFalse(
            Long teacherId,
            Long classId,
            Long sectionId,
            String subject,
            Long academicYearId
    );

    // 🔹 Find by ID (safe)
    Optional<TeacherClass> findByIdAndIsDeletedFalse(Long id);
    
    Optional<TeacherClass> findFirstByTeacher_IdAndIsDeletedFalse(Long teacherId);
    Optional<TeacherClass> findFirstByTeacher_Id(Long teacherId);

	void deleteByTeacherId(Long id);
	
    Optional<TeacherClass> findFirstByTeacher_IdAndIsDeletedIsNullOrIsDeletedFalse(Long teacherId);
}