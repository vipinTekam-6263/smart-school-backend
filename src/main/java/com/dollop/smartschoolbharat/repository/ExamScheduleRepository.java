package com.dollop.smartschoolbharat.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.AcademicYear;
import com.dollop.smartschoolbharat.entity.ExamSchedule;
import com.dollop.smartschoolbharat.entity.SchoolClass;
import com.dollop.smartschoolbharat.entity.Section;

public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {

    boolean existsBySchool_IdAndSchoolClass_IdAndSection_IdAndSubjectAndExamDateAndAcademicYear_IdAndIsDeletedFalse(
            Long schoolId,
            Long classId,
            Long sectionId,
            String subject,
            LocalDate examDate,
            Long academicYearId
    );

    Optional<ExamSchedule> findByIdAndIsDeletedFalse(Long id);

    List<ExamSchedule> findBySchool_IdAndAcademicYear_IdAndIsDeletedFalse(
            Long schoolId,
            Long academicYearId
    );

    List<ExamSchedule> findBySchoolClass_IdAndSection_IdAndAcademicYear_IdAndIsDeletedFalse(
            Long classId,
            Long sectionId,
            Long academicYearId
    );
    
    List<ExamSchedule> findByExamDate(LocalDate date);
    
    List<ExamSchedule> findBySchoolClassAndSectionAndExamDateAfterOrderByExamDateAsc(
    	    SchoolClass schoolClass,
    	    Section section,
    	    LocalDate date
    	);

    List<ExamSchedule> findBySchoolClass_IdAndSection_Id(Long classId, Long sectionId);
    }