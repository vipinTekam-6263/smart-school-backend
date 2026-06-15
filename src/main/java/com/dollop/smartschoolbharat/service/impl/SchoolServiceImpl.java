package com.dollop.smartschoolbharat.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.District;
import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.enums.SchoolStatus;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.DistrictRepository;
import com.dollop.smartschoolbharat.repository.SchoolRepository;
import com.dollop.smartschoolbharat.request.PaginationRequest;
import com.dollop.smartschoolbharat.request.SchoolCreateRequest;
import com.dollop.smartschoolbharat.request.SchoolUpdateRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.SchoolResponse;
import com.dollop.smartschoolbharat.service.interfaces.SchoolService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class SchoolServiceImpl implements SchoolService {

    private final SchoolRepository schoolRepository;
    private final DistrictRepository districtRepository;
    //private final SimpMessagingTemplate template;
    // ================= CREATE SCHOOL =================
    @Override
    public ApiResponse<Long> createSchool(
            SchoolCreateRequest request,
            Long loggedInUserId
    ) {
    	
    	 String code = request.getCode().trim();

        // 1️⃣ Check duplicate code
        if (schoolRepository.existsByCode(request.getCode())) {
            throw new IllegalStateException("School code already exists");
        }

        // 2️⃣ Fetch district
        District district = districtRepository.findById(request.getDistrictId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("District not found"));

        // 3️⃣ Check duplicate school name in same district
        boolean nameExists = schoolRepository
                .existsBySchoolNameAndDistrict_IdAndIsDeletedFalse(
                        request.getSchoolName(),
                        request.getDistrictId()
                );

        if (nameExists) {
            throw new IllegalStateException(
                    "School with same name already exists in this district"
            );
        }

        // 4️⃣ Build school
        School school = School.builder()
                .schoolName(request.getSchoolName())
                .code(code)
                .district(district)
                .state(district.getState())
                .address(request.getAddress())
                .status(SchoolStatus.ACTIVE)
                .createdBy(loggedInUserId)
                .build();

        School saved = schoolRepository.save(school);
//        template.convertAndSend("/topic/dashboard", "UPDATE_STATS");
        return ApiResponse.<Long>builder()
                .status(true)
                .message("School created successfully")
                .data(saved.getId())
                .build();
    }

    // ================= UPDATE SCHOOL =================
    @Override
    public ApiResponse<Void> updateSchool(
            Long schoolId,
            SchoolUpdateRequest request
    ) {

        School school = schoolRepository.findByIdAndIsDeletedFalse(schoolId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        if (request.getSchoolName() != null) {

            boolean nameExists = schoolRepository
                    .existsBySchoolNameAndDistrict_IdAndIsDeletedFalse(
                            request.getSchoolName(),
                            school.getDistrict().getId()
                    );

            if (nameExists &&
                    !request.getSchoolName().equals(school.getSchoolName())) {

                throw new IllegalStateException(
                        "School name already exists in this district"
                );
            }

            school.setSchoolName(request.getSchoolName());
        }

        if (request.getAddress() != null) {
            school.setAddress(request.getAddress());
        }

        if (request.getStatus() != null) {
            school.setStatus(request.getStatus());
        }
        
        schoolRepository.save(school); 
//        template.convertAndSend("/topic/dashboard", "UPDATE_STATS");
        return ApiResponse.<Void>builder()
                .status(true)
                .message("School updated successfully")
                .build();
    }

    // ================= SOFT DELETE =================
    @Override
    public ApiResponse<Void> deleteSchool(Long schoolId) {

        School school = schoolRepository.findByIdAndIsDeletedFalse(schoolId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        school.setIsDeleted(true);
        school.setStatus(SchoolStatus.INACTIVE);

        
        schoolRepository.save(school);
//        template.convertAndSend("/topic/dashboard", "UPDATE_STATS");
        return ApiResponse.<Void>builder()
                .status(true)
                .message("School deleted successfully")
                .build();
    }

    // ================= GET BY ID =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SchoolResponse> getSchoolById(Long schoolId) {

        School school = schoolRepository.findByIdAndIsDeletedFalse(schoolId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        return ApiResponse.<SchoolResponse>builder()
                .status(true)
                .message("School fetched successfully")
                .data(toDto(school))
                .build();
    }

    // ================= GET BY DISTRICT =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Page<SchoolResponse>> getSchoolsByDistrict(
            Long districtId,
            PaginationRequest request
    ) {

        Pageable pageable = PageRequest.of(
                request.getPageNumber(),
                request.getPageSize(),
                Sort.by("createdAt").descending()
        );

        Page<SchoolResponse> page = schoolRepository
                .findByDistrict_IdAndIsDeletedFalse(districtId, pageable)
                .map(this::toDto);

        return ApiResponse.<Page<SchoolResponse>>builder()
                .status(true)
                .message("Schools fetched successfully")
                .data(page)
                .build();
    }

    // ================= DTO MAPPER =================
    private SchoolResponse toDto(School school) {

        return SchoolResponse.builder()
                .id(school.getId())
                .schoolName(school.getSchoolName())
                .code(school.getCode())
                .address(school.getAddress())
                .districtId(
                        school.getDistrict() != null
                                ? school.getDistrict().getId()
                                : null
                )
                .status(school.getStatus())
                .build();
    }

	@Override
	public Page<SchoolResponse> getAllSchools(int page, int size) {

	    Pageable pageable = PageRequest.of(page, size);

	    return schoolRepository.findAll(pageable)
	            .map(this::convertToResponse);
	}
	
	
	private SchoolResponse convertToResponse(School school) {

	    SchoolResponse res = new SchoolResponse();

	    res.setId(school.getId());
	    res.setSchoolName(school.getSchoolName());
	    res.setCode(school.getCode());
	    res.setDistrictId(school.getDistrict().getId());
	    res.setAddress(school.getAddress());
	    res.setStatus(school.getStatus());

	    return res;
	}
	
	@Override
	@Transactional(readOnly = true)
	public long getActiveSchoolsCount() {
	    return schoolRepository.countByIsDeletedFalse();
	}
	}
