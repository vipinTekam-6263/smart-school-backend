package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.StudentClass;

public interface StudentClassRepository extends JpaRepository<StudentClass, Long> {

    Optional<StudentClass> findByStudent_IdAndIsCurrentTrue(Long studentId);
    
    Optional<StudentClass> findByStudent_IdAndIsDeletedFalse(Long studentId);
    

    boolean existsByStudent_IdAndAcademicYear_Id(
            Long studentId,
            Long academicYearId
    );

    @Query("""
            SELECT MAX(sc.rollNo)
            FROM StudentClass sc
            WHERE sc.section.id = :sectionId
            AND sc.academicYear.id = :academicYearId
            """)
    Integer findMaxRollNo(
            Long sectionId,
            Long academicYearId
    );
    List<StudentClass> findBySchoolId(Long schoolId);

    Optional<StudentClass> findByIdAndIsDeletedFalse(Long id);
    
    List<StudentClass> findBySection_Id(Long sectionId);

}