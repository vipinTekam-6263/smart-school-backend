package com.dollop.smartschoolbharat.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.Notice;
import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.Teacher;
import com.dollop.smartschoolbharat.enums.NoticeTarget;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    // 🔹 Get notice by id (not deleted)
    Optional<Notice> findByIdAndIsDeletedFalse(Long id);

    // 🔹 Get all notices of a school
    List<Notice> findBySchool_IdAndIsDeletedFalse(Long schoolId);

    // 🔹 Parent / Teacher visibility filter
    List<Notice> findBySchool_IdAndNoticeForInAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIsDeletedFalse(
            Long schoolId,
            List<NoticeTarget> targets,
            LocalDate today1,
            LocalDate today2
    );
    
    List<Notice> findBySchoolAndIsActiveTrueOrderByStartDateDesc(School school);

    
    List<Notice> findBySchool_Id(Long schoolId);
    
    List<Notice> findBySchool_IdAndIsActiveTrue(Long schoolId);
    long countByIsActiveTrue();
}