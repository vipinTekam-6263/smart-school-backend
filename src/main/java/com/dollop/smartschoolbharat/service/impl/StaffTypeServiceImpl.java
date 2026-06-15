package com.dollop.smartschoolbharat.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.StaffType;
import com.dollop.smartschoolbharat.repository.SchoolRepository;
import com.dollop.smartschoolbharat.repository.StaffTypeRepository;
import com.dollop.smartschoolbharat.request.StaffTypeRequest;
import com.dollop.smartschoolbharat.response.StaffTypeResponse;
import com.dollop.smartschoolbharat.service.interfaces.StaffTypeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StaffTypeServiceImpl implements StaffTypeService {

    private final StaffTypeRepository staffTypeRepository;
    private final SchoolRepository schoolRepository;

    // ===================== CREATE =====================
    @Override
    @Transactional
    public StaffTypeResponse createStaffType(StaffTypeRequest request) {

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new RuntimeException("School not found"));

        StaffType staffType = StaffType.builder()
                .name(request.getName())
                .school(school)
                .active(request.getActive() != null ? request.getActive() : true)
                .build();

        StaffType saved = staffTypeRepository.save(staffType);

        return mapToResponse(saved);
    }

    // ===================== GET BY ID =====================
    @Override
    @Transactional(readOnly = true)
    public Optional<StaffTypeResponse> getStaffTypeById(Long id) {
        return staffTypeRepository.findById(id)
                .map(this::mapToResponse);
    }

    // ===================== GET BY SCHOOL =====================
    @Override
    @Transactional(readOnly = true)
    public List<StaffTypeResponse> getStaffTypesBySchool(Long schoolId) {
        return staffTypeRepository.findBySchool_Id(schoolId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ===================== GET ACTIVE BY SCHOOL =====================
    @Override
    @Transactional(readOnly = true)
    public List<StaffTypeResponse> getActiveStaffTypesBySchool(Long schoolId) {
        return staffTypeRepository.findBySchool_IdAndActiveTrue(schoolId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ===================== MAPPER =====================
    private StaffTypeResponse mapToResponse(StaffType staffType) {
        return StaffTypeResponse.builder()
                .id(staffType.getId())
                .name(staffType.getName())
                .schoolId(staffType.getSchool().getId())
                .schoolName(staffType.getSchool().getSchoolName())
                .active(staffType.getActive())
                .build();
    }
}