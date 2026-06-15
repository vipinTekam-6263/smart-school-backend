package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.Section;
import com.dollop.smartschoolbharat.entity.StudentClass;

public interface SectionRepository extends JpaRepository<Section, Long> {

    // 🔐 school-level safety (update / delete / get)
    Optional<Section> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    // 📄 pagination: sections of a class
    Page<Section> findBySchool_IdAndSchoolClass_Id(
            Long schoolId,
            Long classId,
            Pageable pageable
    );

    // 🚫 prevent duplicate section (A/B/C)
    boolean existsBySchool_IdAndSchoolClass_IdAndName(
            Long schoolId,
            Long classId,
            String name
    );

	Optional<Section> findByIdAndIsDeletedFalse(Long id);
	
	List<Section> findBySchool_IdAndIsDeletedFalse(Long schoolId);
}
