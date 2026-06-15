package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import com.dollop.smartschoolbharat.service.interfaces.DistrictAdminService;
import com.dollop.smartschoolbharat.service.interfaces.OtpService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class DistrictAdminServiceImpl implements DistrictAdminService {

    private final UserRepository userRepository;
    private final DistrictRepository districtRepository;
    private final DistrictAdminRepository districtAdminRepository;
    private final StateAdminRepository stateAdminRepository;
    private final RegistrationTokenRepository registrationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    // ================= REGISTER (STEP 1 - SEND OTP) =================

    @Override
    public ApiResponse<Void> registerDistrictAdmin(DistrictAdminRequest request) {

        District district = districtRepository
                .findByIdAndIsDeletedFalse(request.getDistrictId())
                .orElseThrow(() -> new ResourseNotFoundException("District not found"));

        // 🔐 STATE ADMIN restriction
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails loggedInUser = (CustomUserDetails) authentication.getPrincipal();

        if (loggedInUser.getRole() == RoleType.STATE_ADMIN) {

            StateAdmin stateAdmin = stateAdminRepository
                    .findByUser_Id(loggedInUser.getUserId())
                    .orElseThrow(() -> new ResourseNotFoundException("State admin not found"));

            if (!district.getState().getId()
                    .equals(stateAdmin.getState().getId())) {

                throw new AccessDeniedException(
                        "You can only create district admin in your own state");
            }
        }

        // 1 District = 1 Admin
        if (districtAdminRepository.existsByDistrict_Id(district.getId())) {
            throw new ResourseAlreadyExistsException(
                    "District admin already exists for this district");
        }

        if (userRepository.findByEmailOrMobile(
                request.getEmail(), request.getMobile()).isPresent()) {

            throw new ResourseAlreadyExistsException("User already exists");
        }

        // Remove old token
        registrationTokenRepository.findByEmail(request.getEmail())
                .ifPresent(registrationTokenRepository::delete);

        String otp = otpService.generateOtp();

        RegistrationToken token = RegistrationToken.builder()
                .name(request.getName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(RoleType.DISTRICT_ADMIN)
                .districtId(request.getDistrictId())
                .otpHash(passwordEncoder.encode(otp))
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .attemptCount(0)
                .build();

        registrationTokenRepository.save(token);

        otpService.sendOtp(request.getEmail(), otp);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("OTP sent for District Admin verification")
                .build();
    }

    // ================= VERIFY (STEP 2 - FINAL CREATE) =================

    @Override
    public ApiResponse<Void> verifyDistrictAdmin(DistrictAdminVerifyOtpRequest  request) {

        RegistrationToken token = registrationTokenRepository.findTopByEmailOrderByIdDesc(request.getEmail())
                .orElseThrow(() -> new ResourseNotFoundException("Registration not found"));

        if (token.getExpiryTime().isBefore(LocalDateTime.now())) {
            registrationTokenRepository.delete(token);
            throw new RuntimeException("OTP expired");
        }

        if (token.getAttemptCount() >= 3) {
            registrationTokenRepository.delete(token);
            throw new RuntimeException("Too many attempts. Register again.");
        }

        if (!passwordEncoder.matches(request.getOtp(), token.getOtpHash())) {
            token.setAttemptCount(token.getAttemptCount() + 1);
            registrationTokenRepository.save(token);
            throw new RuntimeException("Invalid OTP");
        }

        District district = districtRepository
                .findById(token.getDistrictId())
                .orElseThrow(() -> new ResourseNotFoundException("District not found"));

        User user = User.builder()
                .name(token.getName())
                .email(token.getEmail())
                .mobile(token.getMobile())
                .password(token.getPassword())
                .role(RoleType.DISTRICT_ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        userRepository.save(user);

        DistrictAdmin admin = DistrictAdmin.builder()
                .user(user)
                .district(district)
                .status(AdminStatus.ACTIVE)
                .build();

        districtAdminRepository.save(admin);

        registrationTokenRepository.delete(token);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("District Admin registered successfully")
                .build();
    }

    // ================= UPDATE =================

    @Override
    public ApiResponse<Void> updateDistrictAdmin(DistrictAdminUpdateRequest request) {

        DistrictAdmin admin = districtAdminRepository.findById(request.getId())
                .orElseThrow(() -> new ResourseNotFoundException("District Admin not found"));

        User user = admin.getUser();

        if (request.getName() != null)
            user.setName(request.getName());

        if (request.getEmail() != null)
            user.setEmail(request.getEmail());

        if (request.getMobile() != null)
            user.setMobile(request.getMobile());

        if (request.getPassword() != null)
            user.setPassword(passwordEncoder.encode(request.getPassword()));

        if (request.getDistrictId() != null) {
            District district = districtRepository.findById(request.getDistrictId())
                    .orElseThrow(() -> new ResourseNotFoundException("District not found"));
            admin.setDistrict(district);
        }

        userRepository.save(user);
        districtAdminRepository.save(admin);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("District Admin updated successfully")
                .build();
    }

    // ================= GET ALL =================

    @Override
    public Page<DistrictAdminResponse> getAllDistrictAdmins(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return districtAdminRepository.findAll(pageable)
                .map(admin -> DistrictAdminResponse.builder()
                        .id(admin.getId())
                        .name(admin.getUser().getName())
                        .email(admin.getUser().getEmail())
                        .mobile(admin.getUser().getMobile())
                        .stateName(admin.getDistrict().getState().getStateName())
                        .districtName(admin.getDistrict().getDistrictName())
                        .status(admin.getStatus())
                        .role(admin.getUser().getRole())
                        .build());
    }

    // ================= DELETE =================

    @Override
    public ApiResponse<Void> deleteDistrictAdmin(Long id) {

        DistrictAdmin admin = districtAdminRepository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("District Admin not found"));

        userRepository.delete(admin.getUser());
        districtAdminRepository.delete(admin);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Deleted successfully")
                .build();
    }

    @Override
    public long countDistrictAdmins() {
        return districtAdminRepository.count();
    }

    @Override
    public ApiResponse<DistrictAdminResponse> getDistrictAdminById(Long id) {

        DistrictAdmin admin = districtAdminRepository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("District Admin not found"));

        DistrictAdminResponse response = DistrictAdminResponse.builder()
                .id(admin.getId())
                .name(admin.getUser().getName())
                .email(admin.getUser().getEmail())
                .mobile(admin.getUser().getMobile())
                .stateName(admin.getDistrict().getState().getStateName())
                .districtName(admin.getDistrict().getDistrictName())
                .status(admin.getStatus())
                .role(admin.getUser().getRole())
                .build();

        return ApiResponse.<DistrictAdminResponse>builder()
                .status(true)
                .message("District Admin fetched successfully")
                .data(response)
                .build();
    }

    @Override
    public ApiResponse<Void> toggleDistrictAdminStatus(Long id, boolean isActive) {

        DistrictAdmin admin = districtAdminRepository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("District Admin not found"));

        admin.setStatus(isActive ? AdminStatus.ACTIVE : AdminStatus.INACTIVE);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("District Admin status updated successfully")
                .build();
    }

    @Override
    public Page<DistrictAdminResponse> searchDistrictAdmins(
            String name,
            Long districtId,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<DistrictAdmin> adminPage;

        if (name != null && !name.trim().isEmpty() && districtId != null) {
            adminPage = districtAdminRepository.search(name, districtId, pageable);
        }
        else if (name != null && !name.trim().isEmpty()) {
            adminPage = districtAdminRepository
                    .findByUser_NameContainingIgnoreCase(name, pageable);
        }
        else if (districtId != null) {
            adminPage = districtAdminRepository
                    .findByDistrict_Id(districtId, pageable);
        }
        else {
            adminPage = districtAdminRepository.findAll(pageable);
        }

        return adminPage.map(admin ->
                DistrictAdminResponse.builder()
                        .id(admin.getId())
                        .name(admin.getUser().getName())
                        .email(admin.getUser().getEmail())
                        .mobile(admin.getUser().getMobile())
                        .stateName(admin.getDistrict().getState().getStateName())
                        .districtName(admin.getDistrict().getDistrictName())
                        .status(admin.getStatus())
                        .role(admin.getUser().getRole())
                        .build()
        );
    }
}