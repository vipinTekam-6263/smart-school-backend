package com.dollop.smartschoolbharat.service.impl;

import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.*;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.*;
import com.dollop.smartschoolbharat.request.*;
import com.dollop.smartschoolbharat.response.*;
import com.dollop.smartschoolbharat.service.interfaces.SectionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class SectionServiceImpl implements SectionService {

    private final SectionRepository sectionRepository;
    private final SchoolRepository schoolRepository;
    private final SchoolClassRepository schoolClassRepository;

    // ================= CREATE =================
    @Override
    public ApiResponse<Long> createSection(SectionCreateRequest request) {

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new ResourseNotFoundException("School not found"));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourseNotFoundException("Class not found"));

        if (sectionRepository.existsBySchool_IdAndSchoolClass_IdAndName(
        		school.getId(),
                schoolClass.getId(),
                request.getName()
        )) {
            throw new IllegalStateException("Section already exists for this class");
        }

        Section section = Section.builder()
                .name(request.getName())
                .school(school)
                .schoolClass(schoolClass)
                .build();

        Section saved = sectionRepository.save(section);

        return ApiResponse.<Long>builder()
                .status(true)
                .message("Section created successfully")
                .data(saved.getId())
                .build();
    }

    // ================= UPDATE =================
    @Override
    public ApiResponse<Void> updateSection(
            Long sectionId,
            SectionUpdateRequest request,
            Long schoolId
    ) {

        Section section = sectionRepository
                .findByIdAndSchool_Id(sectionId, schoolId)
                .orElseThrow(() -> new ResourseNotFoundException("Section not found"));

        if (request.getName() != null) {
            section.setName(request.getName());
        }

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Section updated successfully")
                .build();
    }

    // ================= DELETE =================
    @Override
    public ApiResponse<Void> deleteSection(
            Long sectionId,
            Long schoolId
    ) {

        Section section = sectionRepository
                .findByIdAndSchool_Id(sectionId, schoolId)
                .orElseThrow(() -> new ResourseNotFoundException("Section not found"));

        sectionRepository.delete(section);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Section deleted successfully")
                .build();
    }

    // ================= GET BY ID =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SectionResponse> getSectionById(
            Long sectionId,
            Long schoolId
    ) {

        Section section = sectionRepository
                .findByIdAndSchool_Id(sectionId, schoolId)
                .orElseThrow(() -> new ResourseNotFoundException("Section not found"));

        return ApiResponse.<SectionResponse>builder()
                .status(true)
                .message("Section fetched successfully")
                .data(toDto(section))
                .build();
    }

    // ================= GET BY CLASS (PAGINATION) =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Page<SectionResponse>> getSectionsByClass(
            Long classId,
            PaginationRequest request,
            Long schoolId
    ) {

        Pageable pageable = PageRequest.of(
                request.getPageNumber(),
                request.getPageSize()
        );

        Page<SectionResponse> page = sectionRepository
                .findBySchool_IdAndSchoolClass_Id(schoolId, classId, pageable)
                .map(this::toDto);

        return ApiResponse.<Page<SectionResponse>>builder()
                .status(true)
                .message("Sections fetched successfully")
                .data(page)
                .build();
    }

    // ================= DTO MAPPER =================
    private SectionResponse toDto(Section section) {

        return SectionResponse.builder()
                .id(section.getId())
                .name(section.getName())
                .classId(section.getSchoolClass().getId())
                .schoolId(section.getSchool().getId())
                .build();
    }
    
    @Transactional(readOnly = true)
    @Override
    public List<SectionResponse> getAllSections(Long schoolId) {

        List<Section> sections = sectionRepository.findBySchool_IdAndIsDeletedFalse(schoolId);

        return sections.stream()
                .map(section -> SectionResponse.builder()
                        .id(section.getId())
                        .name(section.getName())
                        .build()
                )
                .toList();
    }
}
