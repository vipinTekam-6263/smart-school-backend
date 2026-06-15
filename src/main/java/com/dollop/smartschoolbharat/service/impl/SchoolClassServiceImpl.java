package com.dollop.smartschoolbharat.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.SchoolClass;
import com.dollop.smartschoolbharat.repository.SchoolClassRepository;
import com.dollop.smartschoolbharat.service.interfaces.SchoolClassService;

import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class SchoolClassServiceImpl implements SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;

    // ================= CREATE =================
    @Override
    @Transactional
    public SchoolClass createClass(SchoolClass schoolClass) {

        Long schoolId = schoolClass.getSchool().getId();

        if (schoolClassRepository.existsBySchool_IdAndName(
                schoolId,
                schoolClass.getName())) {

            throw new RuntimeException("Class already exists in this school");
        }
        
        schoolClass.setIsActive(true);

        return schoolClassRepository.save(schoolClass);
    }

    // ================= GET BY ID =================
    @Override
    @Transactional(readOnly = true)
    public Optional<SchoolClass> getClassById(Long id) {
        return schoolClassRepository.findById(id);
    }

    // ================= GET BY SCHOOL =================
    @Override
    @Transactional(readOnly = true)
    public List<SchoolClass> getClassesBySchool(Long schoolId) {
        return schoolClassRepository.findBySchool_IdAndIsDeletedFalse(schoolId);
    }
    // ================= UPDATE =================
    @Override
    @Transactional
    public SchoolClass updateClass(Long id, SchoolClass updatedClass) {

        SchoolClass existing = schoolClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        // 🔥 update fields
        existing.setName(updatedClass.getName());

        // optional (agar isActive hai)
		/*
		 * try { existing.getClass().getMethod("setIsActive", Boolean.class)
		 * .invoke(existing,
		 * updatedClass.getClass().getMethod("getIsActive").invoke(updatedClass)); }
		 * catch (Exception ignored) {}
		 */
        existing.setIsActive(updatedClass.getIsActive());
        return schoolClassRepository.save(existing);
    }

    // ================= DELETE =================
    @Override
    @Transactional
    public void deleteClass(Long id) {

        SchoolClass existing = schoolClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        // 🔥 OPTION 1: HARD DELETE
       // schoolClassRepository.delete(existing);

        // 🔥 OPTION 2: SOFT DELETE (agar isDeleted field hai)
        
        existing.setIsDeleted(true);
        schoolClassRepository.save(existing);
        
    }
}