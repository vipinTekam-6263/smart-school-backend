package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.RegistrationToken;
import com.dollop.smartschoolbharat.entity.StateAdmin;
import com.dollop.smartschoolbharat.entity.States;
import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.AdminStatus;
import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.enums.UserStatus;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.RegistrationTokenRepository;
import com.dollop.smartschoolbharat.repository.StateAdminRepository;
import com.dollop.smartschoolbharat.repository.StateRepository;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.request.StateAdminRegistrationRequest;
import com.dollop.smartschoolbharat.request.StateAdminUpdateRequest;
import com.dollop.smartschoolbharat.request.StateAdminVerifyOtpRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.StateAdminResponse;
import com.dollop.smartschoolbharat.service.interfaces.OtpService;
import com.dollop.smartschoolbharat.service.interfaces.StateAdminService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class StateAdminServiceImpl implements StateAdminService {

    private final UserRepository userRepository;
    private final StateRepository stateRepository;
    private final PasswordEncoder passwordEncoder;
    private final StateAdminRepository stateAdminRepository;
    private final OtpService otpService;
    private final RegistrationTokenRepository registrationTokenRepository;

    // ================= REGISTER =================
    @Override
    public ApiResponse<Void> registerStateAdmin(StateAdminRegistrationRequest request) {

        // 1️⃣ Check existing permanent user
        if (userRepository.findByEmailOrMobile(request.getEmail(), request.getMobile()).isPresent()) {
            throw new ResourseAlreadyExistsException("User already exists");
        }

        // 2️⃣ Remove old pending registration if exists
        registrationTokenRepository.findByEmail(request.getEmail())
                .ifPresent(registrationTokenRepository::delete);

        // 3️⃣ Generate OTP
        String otp = otpService.generateOtp();

        // 4️⃣ Save temporary registration with hashed OTP
        RegistrationToken token = RegistrationToken.builder()
                .name(request.getName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(RoleType.STATE_ADMIN)
                .stateId(request.getStateId())
                .otpHash(passwordEncoder.encode(otp))   // hashed OTP
                .expiryTime(LocalDateTime.now(ZoneOffset.UTC).plusMinutes(30))
                .attemptCount(0)
                .verified(false)
                .build();

        registrationTokenRepository.save(token);

        // 5️⃣ Send OTP
        otpService.sendOtp(request.getEmail(), otp);
        System.out.println("GENERATED OTP: " + otp + " (for DB verification)");

        return ApiResponse.<Void>builder()
                .status(true)
                .message("OTP sent for verification")
                .build();
    }

    // ================= VERIFY OTP =================
    @Override
    @Transactional
    public ApiResponse<Void> verifyStateAdminOtp(StateAdminVerifyOtpRequest request) {

        RegistrationToken token = registrationTokenRepository
                .findTopByEmailOrderByIdDesc(request.getEmail())
                .orElseThrow(() -> new ResourseNotFoundException("Registration not found"));

        // Logging for debug
        System.out.println("DB OTP (hashed): " + token.getOtpHash());
        System.out.println("Request OTP: " + request.getOtp());
        System.out.println("Expiry time: " + token.getExpiryTime());
        System.out.println("Current time: " + LocalDateTime.now(ZoneOffset.UTC));

        // 1️⃣ Expiry check
        if (token.getExpiryTime().isBefore(LocalDateTime.now(ZoneOffset.UTC))) {
            registrationTokenRepository.delete(token);
            throw new RuntimeException("OTP expired");
        }

        // 2️⃣ Attempt limit protection
        if (token.getAttemptCount() >= 3) {
            registrationTokenRepository.delete(token);
            throw new RuntimeException("Too many attempts. Please register again.");
        }

        // 3️⃣ OTP validation using passwordEncoder (hashed)
        if (!passwordEncoder.matches(request.getOtp(), token.getOtpHash())) {
            token.setAttemptCount(token.getAttemptCount() + 1);
            registrationTokenRepository.save(token);
            throw new RuntimeException("Invalid OTP");
        }

        // 4️⃣ Mark verified
        token.setVerified(true);
        registrationTokenRepository.save(token);

        // 5️⃣ Create User
        User user = User.builder()
                .name(token.getName())
                .email(token.getEmail())
                .mobile(token.getMobile())
                .password(token.getPassword())
                .role(token.getRole())
                .status(UserStatus.ACTIVE) 
                .build();
        userRepository.save(user);

        // 6️⃣ Create StateAdmin
        States state = stateRepository.findById(token.getStateId())
                .orElseThrow(() -> new ResourseNotFoundException("State not found"));

        StateAdmin admin = StateAdmin.builder()
                .user(user)
                .state(state)
                .status(AdminStatus.ACTIVE)
                .build();
        stateAdminRepository.save(admin);

        // 7️⃣ Delete temporary token
        registrationTokenRepository.delete(token);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("State Admin registered successfully")
                .build();
    }

    // ================= UPDATE =================
    @Override
    public ApiResponse<Void> updateStateAdmin(StateAdminUpdateRequest request) {

        StateAdmin admin = stateAdminRepository.findById(request.getId())
                .orElseThrow(() -> new ResourseNotFoundException("State Admin not found"));

        User user = admin.getUser();

        if (request.getName() != null)
            user.setName(request.getName());

        if (request.getEmail() != null)
            user.setEmail(request.getEmail());

        if (request.getMobile() != null)
            user.setMobile(request.getMobile());

        if (request.getPassword() != null)
            user.setPassword(passwordEncoder.encode(request.getPassword()));

        if (request.getStateId() != null) {
            States state = stateRepository.findById(request.getStateId())
                    .orElseThrow(() -> new ResourseNotFoundException("State not found"));
            admin.setState(state);
        }

        userRepository.save(user);
        stateAdminRepository.save(admin);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("State Admin updated successfully")
                .build();
    }

    // ================= GET ALL =================
    @Override
    public Page<StateAdminResponse> getAllStateAdmins(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return stateAdminRepository.findAll(pageable)
                .map(admin -> StateAdminResponse.builder()
                        .id(admin.getId())
                        .name(admin.getUser().getName())
                        .email(admin.getUser().getEmail())
                        .mobile(admin.getUser().getMobile())
                        .stateName(admin.getState().getStateName())
                        .status(admin.getStatus())
                        .role(admin.getUser().getRole())
                        .build());
    }

    // ================= GET BY ID =================
    @Override
    public ApiResponse<StateAdminResponse> getStateAdminById(Long id) {

        StateAdmin admin = stateAdminRepository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("State Admin not found"));

        StateAdminResponse response = StateAdminResponse.builder()
                .id(admin.getId())
                .name(admin.getUser().getName())
                .email(admin.getUser().getEmail())
                .mobile(admin.getUser().getMobile())
                .stateName(admin.getState().getStateName())
                .status(admin.getStatus())
                .role(admin.getUser().getRole())
                .build();

        return ApiResponse.<StateAdminResponse>builder()
                .status(true)
                .message("State Admin fetched successfully")
                .data(response)
                .build();
    }

    // ================= DELETE =================
    @Override
    public ApiResponse<Void> deleteStateAdmin(Long id) {

        StateAdmin admin = stateAdminRepository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("State Admin not found"));

        User user = admin.getUser();

        stateAdminRepository.delete(admin);
        userRepository.delete(user);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Deleted successfully")
                .build();
    }

    // ================= TOGGLE STATUS =================
    @Override
    public ApiResponse<Void> toggleStateAdminStatus(Long id, boolean isActive) {

        StateAdmin admin = stateAdminRepository.findById(id)
                .orElseThrow(() -> new ResourseNotFoundException("State Admin not found"));

        admin.setStatus(isActive ? AdminStatus.ACTIVE : AdminStatus.INACTIVE);

        stateAdminRepository.save(admin);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Status updated successfully")
                .build();
    }

    // ================= COUNT =================
    @Override
    public long countStateAdmins() {
        return stateAdminRepository.count();
    }
}