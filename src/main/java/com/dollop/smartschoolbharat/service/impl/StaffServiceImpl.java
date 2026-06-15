package com.dollop.smartschoolbharat.service.impl;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.*;
import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.enums.StaffStatus;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.*;
import com.dollop.smartschoolbharat.request.StaffRequest;
import com.dollop.smartschoolbharat.response.StaffResponse;
import com.dollop.smartschoolbharat.security.CustomUserDetails;
import com.dollop.smartschoolbharat.service.interfaces.StaffService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class StaffServiceImpl implements StaffService {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final SchoolAdminRepository schoolAdminRepository;
    private final SchoolRepository schoolRepository;
    private final StaffTypeRepository staffTypeRepository;

    // ================= HELPER =================
    private Long getLoggedInUserId() {
        CustomUserDetails principal =
                (CustomUserDetails) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();
        return principal.getUserId();
    }

    // ================= CREATE =================
    @Override
    public StaffResponse createStaff(StaffRequest request) {

        Long loggedInUserId = getLoggedInUserId();

        User loggedInUser = userRepository.findById(loggedInUserId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("User not found"));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("User not found"));

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        StaffType staffType = staffTypeRepository.findById(request.getStaffTypeId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("Staff type not found"));

        // Restrict SchoolAdmin
        if (loggedInUser.getRole() == RoleType.SCHOOL_ADMIN) {

            SchoolAdmin schoolAdmin = schoolAdminRepository
                    .findByUser_IdAndIsDeletedFalse(loggedInUserId)
                    .orElseThrow(() ->
                            new ResourseNotFoundException("School admin not found"));

            if (!schoolAdmin.getSchool().getId().equals(school.getId())) {
                throw new IllegalStateException(
                        "You can create staff only in your school");
            }
        }

        if (staffRepository.findByUser_IdAndIsDeletedFalse(user.getId()).isPresent()) {
            throw new IllegalStateException("Staff already exists for this user");
        }

        Staff staff = Staff.builder()
                .user(user)
                .school(school)
                .staffType(staffType)
                .designation(request.getDesignation())
                .qualification(request.getQualification())
                .subject(request.getSubject())
                .status(StaffStatus.ACTIVE)
                .build();

        Staff saved = staffRepository.save(staff);

        return mapToResponse(saved);
    }

    // ================= READ =================
    @Override
    @Transactional(readOnly = true)
    public StaffResponse getStaffById(Long staffId) {
        return mapToResponse(
                staffRepository.findByIdAndIsDeletedFalse(staffId)
                        .orElseThrow(() ->
                                new ResourseNotFoundException("Staff not found"))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public StaffResponse getStaffByUserId(Long userId) {
        return mapToResponse(
                staffRepository.findByUser_IdAndIsDeletedFalse(userId)
                        .orElseThrow(() ->
                                new ResourseNotFoundException("Staff not found"))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffResponse> getStaffBySchool(Long schoolId) {
        return staffRepository.findBySchool_IdAndIsDeletedFalse(schoolId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffResponse> getStaffByStaffType(Long staffTypeId) {
        return staffRepository.findByStaffType_IdAndIsDeletedFalse(staffTypeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ================= UPDATE STATUS =================
    @Override
    public StaffResponse updateStaffStatus(Long staffId, StaffStatus status) {

        Staff staff = staffRepository
                .findByIdAndIsDeletedFalse(staffId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Staff not found"));

        staff.setStatus(status);

        if (status == StaffStatus.INACTIVE) {
            staff.setIsDeleted(true);
        }

        return mapToResponse(staff);
    }

    // ================= MAPPER =================
    private StaffResponse mapToResponse(Staff staff) {
        return StaffResponse.builder()
                .id(staff.getId())
                .userId(staff.getUser().getId())
                .name(staff.getUser().getName())
                .email(staff.getUser().getEmail())
                .mobile(staff.getUser().getMobile())
                .schoolId(staff.getSchool().getId())
                .schoolName(staff.getSchool().getSchoolName())
                .staffTypeId(staff.getStaffType().getId())
                .staffTypeName(staff.getStaffType().getName())
                .designation(staff.getDesignation())
                .qualification(staff.getQualification())
                .subject(staff.getSubject())
                .status(staff.getStatus())
                .build();
    }
}