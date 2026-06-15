package com.dollop.smartschoolbharat.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dollop.smartschoolbharat.entity.Homework;
import com.dollop.smartschoolbharat.entity.SchoolClass;
import com.dollop.smartschoolbharat.entity.Section;
import com.dollop.smartschoolbharat.enums.HomeworkStatus;

public interface HomeworkRepository extends JpaRepository<Homework, Long> {

    // ================= BASIC =================
    List<Homework> findByTeacher_Id(Long teacherId);

    List<Homework> findByTeacher_IdAndIsActiveTrue(Long teacherId);

    long countByTeacher_IdAndDueDateGreaterThanEqualAndIsActiveTrue(
            Long teacherId, LocalDate date);

    List<Homework> findBySection_IdAndIsActiveTrue(Long sectionId);

    List<Homework> findBySchoolClassAndSection(SchoolClass schoolClass, Section section);

    Optional<Homework> findBySection_Id(Long sectionId);

    long countByStatusAndIsActiveTrue(HomeworkStatus status);

    // ================= JOIN FETCH (IMPORTANT - NO LAZY ERROR) =================

    // ✅ Teacher wise
    @Query("""
        SELECT h FROM Homework h
        JOIN FETCH h.schoolClass
        JOIN FETCH h.section
        JOIN FETCH h.teacher t
        JOIN FETCH t.user
        WHERE h.teacher.id = :teacherId
    """)
    List<Homework> findByTeacherWithDetails(@Param("teacherId") Long teacherId);

    // ✅ Class + Section wise (Parent)
    @Query("""
        SELECT h FROM Homework h
        JOIN FETCH h.schoolClass
        JOIN FETCH h.section
        JOIN FETCH h.teacher t
        JOIN FETCH t.user
        WHERE h.schoolClass.id = :classId 
        AND h.section.id = :sectionId
    """)
    List<Homework> findByClassSectionWithDetails(
            @Param("classId") Long classId,
            @Param("sectionId") Long sectionId
    );

    // ✅ Admin (All)
    @Query("""
        SELECT h FROM Homework h
        JOIN FETCH h.schoolClass
        JOIN FETCH h.section
        JOIN FETCH h.teacher t
        JOIN FETCH t.user
    """)
    List<Homework> findAllWithDetails();
}