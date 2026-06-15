package com.dollop.smartschoolbharat.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.dollop.smartschoolbharat.entity.Parent;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.StudentParentMapping;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.ParentRepository;
import com.dollop.smartschoolbharat.repository.StudentParentMappingRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.service.interfaces.StudentParentMappingService;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentParentMappingServiceImpl implements StudentParentMappingService {

    private final StudentParentMappingRepository mappingRepository;
    private final ParentRepository parentRepository;
    private final StudentRepository studentRepository;

    // ================= LINK =================
    @Override
    public ApiResponse<Long> linkParentToStudent(
            Long parentId,
            Long studentId,
            String relation
    ) {

        Parent parent = parentRepository
                .findByIdAndIsDeletedFalse(parentId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Parent not found"));

        Student student = studentRepository
                .findById(studentId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Student not found"));

        if (mappingRepository
                .existsByStudent_IdAndParent_IdAndIsDeletedFalse(
                        studentId,
                        parentId)) {

            throw new IllegalStateException(
                    "Parent already linked to this student");
        }

        StudentParentMapping mapping =
                StudentParentMapping.builder()
                        .parent(parent)
                        .student(student)
                        .relation(relation)
                        .build();

        StudentParentMapping saved =
                mappingRepository.save(mapping);

        return ApiResponse.<Long>builder()
                .status(true)
                .message("Parent linked to student successfully")
                .data(saved.getId())
                .build();
    }

    // ================= GET CHILDREN =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentParentMapping>>
    getChildrenOfParent(Long parentId) {

        List<StudentParentMapping> list =
                mappingRepository
                        .findByParent_IdAndIsDeletedFalse(parentId);

        return ApiResponse.<List<StudentParentMapping>>builder()
                .status(true)
                .message("Children fetched successfully")
                .data(list)
                .build();
    }

    // ================= UNLINK =================
    @Override
    public ApiResponse<Void> unlinkParent(Long mappingId) {

        StudentParentMapping mapping =
                mappingRepository
                        .findByIdAndIsDeletedFalse(mappingId)
                        .orElseThrow(() ->
                                new ResourseNotFoundException(
                                        "Mapping not found"));

        mapping.setIsDeleted(true);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Parent unlinked successfully")
                .build();
    }
}