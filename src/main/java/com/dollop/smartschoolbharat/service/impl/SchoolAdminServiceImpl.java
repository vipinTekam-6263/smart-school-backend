package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.*;
import com.dollop.smartschoolbharat.enums.*;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.*;
import com.dollop.smartschoolbharat.request.*;
import com.dollop.smartschoolbharat.response.*;
import com.dollop.smartschoolbharat.security.CustomUserDetails;
import com.dollop.smartschoolbharat.service.interfaces.OtpService;
import com.dollop.smartschoolbharat.service.interfaces.SchoolAdminService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class SchoolAdminServiceImpl implements SchoolAdminService {

    private final SchoolRepository schoolRepository;
    private final SchoolAdminRepository schoolAdminRepository;
    private final UserRepository userRepository;
    private final RegistrationTokenRepository registrationTokenRepository;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;
    private final DistrictAdminRepository districtAdminRepository;

    // =========================================================
    // ================= OTP REGISTRATION ======================
    // =========================================================

    @Override
    public ApiResponse<Void> registerSchoolAdmin(
            SchoolAdminRegistrationRequest request) {

        // 1️⃣ Fetch school (null-safe)
        School school = schoolRepository
                .findByIdAndNotDeleted(request.getSchoolId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        // 🔐 SECURITY CHECK
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        CustomUserDetails principal =
                (CustomUserDetails) auth.getPrincipal();

        if (principal.getRole() == RoleType.DISTRICT_ADMIN) {
            DistrictAdmin districtAdmin =
                    districtAdminRepository
                            .findByUser_Id(principal.getUserId())
                            .orElseThrow(() ->
                                    new ResourseNotFoundException(
                                            "District admin not found"));

            if (!school.getDistrict().getId()
                    .equals(districtAdmin.getDistrict().getId())) {
                throw new AccessDeniedException(
                        "You can create school admin only in your own district");
            }
        }

        // 3️⃣ Check existing admin (null-safe)
        if (schoolAdminRepository.existsBySchool_IdAndIsDeletedFalse(school.getId())) {
            throw new ResourseAlreadyExistsException(
                    "This school already has an active admin");
        }

        // 4️⃣ Check existing user
        if (userRepository.findByEmailOrMobile(
                request.getEmail(), request.getMobile()).isPresent()) {
            throw new ResourseAlreadyExistsException("User already exists");
        }

        // 5️⃣ Remove old token
        registrationTokenRepository.findByEmail(request.getEmail())
                .ifPresent(registrationTokenRepository::delete);

        // 6️⃣ Generate OTP
        String otp = otpService.generateOtp();

        RegistrationToken token = RegistrationToken.builder()
                .name(request.getName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(RoleType.SCHOOL_ADMIN)
                .schoolId(request.getSchoolId())
                .otpHash(passwordEncoder.encode(otp))
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .attemptCount(0)
                .build();

        registrationTokenRepository.save(token);

        otpService.sendOtp(request.getEmail(), otp);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("OTP sent for School Admin verification")
                .build();
    }

    @Override
    public ApiResponse<Void> verifySchoolAdmin(
            StateAdminVerifyOtpRequest request) {

        RegistrationToken token = registrationTokenRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourseNotFoundException("Registration not found"));

        if (token.getExpiryTime().isBefore(LocalDateTime.now())) {
            registrationTokenRepository.delete(token);
            throw new RuntimeException("OTP expired");
        }

        if (!passwordEncoder.matches(request.getOtp(), token.getOtpHash())) {
            token.setAttemptCount(token.getAttemptCount() + 1);
            registrationTokenRepository.save(token);
            throw new RuntimeException("Invalid OTP");
        }

        // Null-safe fetch school
        School school = schoolRepository
                .findByIdAndNotDeleted(token.getSchoolId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        User user = User.builder()
                .name(token.getName())
                .email(token.getEmail())
                .mobile(token.getMobile())
                .password(token.getPassword())
                .role(RoleType.SCHOOL_ADMIN)
                .status(UserStatus.ACTIVE)
                .school(school)   
                .build();

        userRepository.save(user);

        SchoolAdmin admin = SchoolAdmin.builder()
                .user(user)
                .school(school)
                .status(AdminStatus.ACTIVE)
                .build();

        schoolAdminRepository.save(admin);
        registrationTokenRepository.delete(token);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("School Admin registered successfully")
                .build();
    }

    // =========================================================
    // ================= ASSIGN EXISTING USER ==================
    // =========================================================

    @Override
    public ApiResponse<Long> assignSchoolAdmin(
            Long userId,
            Long schoolId,
            Long loggedInUserId) {


        // ✅ Fetch school (only not deleted)
        School school = schoolRepository.findByIdAndIsDeletedFalse(schoolId)
                .orElseThrow(() -> new ResourseNotFoundException("School not found"));

        // ✅ Fetch user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourseNotFoundException("User not found"));

        // ✅ Check if user is already a school admin
        if (schoolAdminRepository.existsByUser_IdAndIsDeletedFalse(userId)) {
            throw new IllegalStateException("User is already a school admin");
        }

        // ✅ Check if school already has an active admin
        if (schoolAdminRepository.existsBySchool_IdAndIsDeletedFalse(schoolId)) {
            throw new IllegalStateException("School already has an active admin");
        }

        // ✅ Assign role
        user.setRole(RoleType.SCHOOL_ADMIN);

        // ✅ Create new SchoolAdmin
        SchoolAdmin admin = SchoolAdmin.builder()
                .user(user)
                .school(school)
                .status(AdminStatus.ACTIVE)
                .createdBy(loggedInUserId)
                .build();

        // ✅ Save to DB
        SchoolAdmin saved = schoolAdminRepository.save(admin);

        // ✅ Return response
        return ApiResponse.<Long>builder()
                .status(true)
                .message("School admin assigned successfully")
                .data(saved.getId())
                .build();    }

    // =========================================================
    // ================= DEACTIVATE =============================
    // =========================================================

    @Override
    public ApiResponse<Void> deactivateSchoolAdmin(
            Long schoolAdminId,
            Long loggedInUserId) {

        SchoolAdmin admin = schoolAdminRepository
        		.findByIdAndIsDeletedFalse(schoolAdminId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("School admin not found"));

        admin.setStatus(AdminStatus.INACTIVE);
        admin.setIsDeleted(true);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("School admin deactivated successfully")
                .build();
    }

    // =========================================================
    // ================= GET BY SCHOOL =========================
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<SchoolAdminResponse>> getAdminsBySchool(
            Long schoolId,
            Long loggedInUserId) {

        School school = schoolRepository.findByIdAndNotDeleted(schoolId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        List<SchoolAdminResponse> responses =
                schoolAdminRepository
                        . findBySchoolAndIsDeletedFalse(school)
                        .stream()
                        .map(this::toDto)
                        .toList();

        return ApiResponse.<List<SchoolAdminResponse>>builder()
                .status(true)
                .message("School admins fetched successfully")
                .data(responses)
                .build();
    }

    // =========================================================
    // ================= TOGGLE STATUS =========================
    // =========================================================

    @Override
    public ApiResponse<Void> toggleSchoolAdminStatus(Long id, boolean isActive) {

        SchoolAdmin admin = schoolAdminRepository.findById(id)
                .orElseThrow(() ->
                        new ResourseNotFoundException("School admin not found"));

        admin.setStatus(isActive ? AdminStatus.ACTIVE : AdminStatus.INACTIVE);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Status updated successfully")
                .build();
    }

    // =========================================================
    // ================= COUNT ================================
    // =========================================================

    @Override
    public long countSchoolAdmins() {
        return schoolAdminRepository.count();
    }

    // ================= DTO MAPPER =================
    private SchoolAdminResponse toDto(SchoolAdmin admin) {
        return SchoolAdminResponse.builder()
                .id(admin.getId())
                .userId(admin.getUser().getId())
                .name(admin.getUser().getName())
                .email(admin.getUser().getEmail())
                .mobile(admin.getUser().getMobile())
                .schoolId(admin.getSchool().getId())
                .status(admin.getStatus())
                .build();
    }
}