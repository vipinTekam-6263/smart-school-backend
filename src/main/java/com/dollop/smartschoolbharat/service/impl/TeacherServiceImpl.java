	package com.dollop.smartschoolbharat.service.impl;
	
	import java.time.LocalDateTime;
	import java.util.List;
	import java.util.stream.Collectors;
	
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
	import com.dollop.smartschoolbharat.exception.*;
	import com.dollop.smartschoolbharat.repository.*;
	import com.dollop.smartschoolbharat.request.*;
	import com.dollop.smartschoolbharat.response.ApiResponse;
	import com.dollop.smartschoolbharat.response.PageResponse;
	import com.dollop.smartschoolbharat.response.TeacherResponse;
	import com.dollop.smartschoolbharat.security.CustomUserDetails;
	import com.dollop.smartschoolbharat.service.interfaces.OtpService;
	import com.dollop.smartschoolbharat.service.interfaces.TeacherService;
	
	import lombok.RequiredArgsConstructor;
	
	@Service
	@RequiredArgsConstructor
	@Transactional
	public class TeacherServiceImpl implements TeacherService {
	
	    private final TeacherRepository teacherRepository;
	    private final SchoolRepository schoolRepository;
	    private final SchoolAdminRepository schoolAdminRepository;
	    private final UserRepository userRepository;
	    private final RegistrationTokenRepository registrationTokenRepository;
	    private final PasswordEncoder passwordEncoder;
	    private final OtpService otpService;
	    private final StaffTypeRepository stafftypeRepository;
	    private final TeacherClassRepository teacherClassRepository;
	
	    // ======================================================
	    // ================= REGISTER (SEND OTP) =================
	    // ======================================================
	
	    @Override
	    public ApiResponse<Void> registerTeacher(TeacherRegistrationRequest request) {
	
	        School school = schoolRepository.findById(request.getSchoolId())
	                .orElseThrow(() ->
	                        new ResourseNotFoundException("School not found"));
	
	        // 🔐 Role Based Restriction
	        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();
	
	        if (principal.getRole() == RoleType.SCHOOL_ADMIN) {
	
	            SchoolAdmin schoolAdmin = schoolAdminRepository
	                    .findByUser_Id(principal.getUserId())
	                    .orElseThrow(() ->
	                            new ResourseNotFoundException("School admin not found"));
	
	            if (!schoolAdmin.getSchool().getId().equals(request.getSchoolId())) {
	                throw new AccessDeniedException(
	                        "You can create teacher only in your own school");
	            }
	        }
	
	        // duplicate check
	        if (userRepository.findByEmailOrMobile(
	                request.getEmail(), request.getMobile()).isPresent()) {
	            throw new ResourseAlreadyExistsException("User already exists");
	        }
	
	        registrationTokenRepository.findByEmail(request.getEmail())
	                .ifPresent(registrationTokenRepository::delete);
	
	        String otp = otpService.generateOtp();
	
	        // ✅ FETCH STAFF TYPE FROM DB (IMPORTANT FIX)
	        StaffType staffType = stafftypeRepository.findByName("TEACHER")
	                .orElseThrow(() ->
	                        new ResourseNotFoundException("StaffType not found"));
	
	        RegistrationToken token = RegistrationToken.builder()
	                .name(request.getName())
	                .email(request.getEmail())
	                .mobile(request.getMobile())
	                .password(passwordEncoder.encode(request.getPassword()))
	                .role(RoleType.STAFF)
	                .schoolId(request.getSchoolId())
	                .staffType(staffType)   // 🔥 FIXED HERE
	                .otpHash(passwordEncoder.encode(otp))
	                .expiryTime(LocalDateTime.now().plusMinutes(5))
	                .attemptCount(0)
	                .build();
	
	        registrationTokenRepository.save(token);
	
	        otpService.sendOtp(request.getEmail(), otp);
	
	        return ApiResponse.<Void>builder()
	                .status(true)
	                .message("OTP sent for Teacher verification")
	                .build();
	    }
	    // ======================================================
	    // ================= VERIFY OTP ==========================
	    // ======================================================
	
	    @Override
	    public ApiResponse<Void> verifyTeacher(
	            TeacherVerifyOtpRequest request) {
	
	        RegistrationToken token = registrationTokenRepository
	                .findByEmail(request.getEmail())
	                .orElseThrow(() ->
	                        new ResourseNotFoundException("Registration not found"));
	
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
	
	        School school = schoolRepository.findById(token.getSchoolId())
	                .orElseThrow(() ->
	                        new ResourseNotFoundException("School not found"));
	
	        User user = User.builder()
	                .name(token.getName())
	                .email(token.getEmail())
	                .mobile(token.getMobile())
	                .password(token.getPassword())
	                .role(RoleType.TEACHER)
	                .status(UserStatus.ACTIVE)
	                .school(school)   
	                .build();
	
	        userRepository.save(user);
	
	        Teacher teacher = Teacher.builder()
	                .user(user)
	                .school(school)
	                .designation(request.getDesignation())
	                .qualification(request.getQualification())
	                .subject(request.getSubject())
	                .status(TeacherStatus.ACTIVE)
	                .staffType(token.getStaffType())   // 🔥 ADD THIS
	                .build();
	
	        teacherRepository.save(teacher);
	
	        registrationTokenRepository.delete(token);
	
	        return ApiResponse.<Void>builder()
	                .status(true)
	                .message("Teacher registered successfully")
	                .build();
	    }
	    
	    @Override
	    public ApiResponse<Void> updateTeacher(Long id, TeacherUpdateRequest request) {
	
	        // 🔍 1. Teacher fetch karo
	        Teacher teacher = teacherRepository.findById(id)
	                .orElseThrow(() ->
	                        new ResourseNotFoundException("Teacher not found"));
	
	        // 🔐 2. Role-based restriction (same as register)
	        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();
	
	        if (principal.getRole() == RoleType.SCHOOL_ADMIN) {
	
	            SchoolAdmin schoolAdmin = schoolAdminRepository
	                    .findByUser_Id(principal.getUserId())
	                    .orElseThrow(() ->
	                            new ResourseNotFoundException("School admin not found"));
	
	            // ❌ dusre school ke teacher ko update nahi kar sakta
	            if (!teacher.getSchool().getId().equals(schoolAdmin.getSchool().getId())) {
	                throw new AccessDeniedException(
	                        "You can update teacher only in your own school");
	            }
	        }
	
	        // 🔁 3. Duplicate check (email/mobile change hone pe)
	        if (!teacher.getUser().getEmail().equals(request.getEmail()) ||
	            !teacher.getUser().getMobile().equals(request.getMobile())) {
	
	        	userRepository.findByEmailOrMobile(request.getEmail(), request.getMobile())
	            .ifPresent(u -> {
	                if (!u.getId().equals(teacher.getUser().getId())) {
	                    throw new ResourseAlreadyExistsException("User already exists");
	                }
	            });
	        }
	
	        // 📝 4. Update user details
	        User user = teacher.getUser();
	        user.setName(request.getName());
	        user.setEmail(request.getEmail());
	        user.setMobile(request.getMobile());
	
	        // password optional update
	        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
	            user.setPassword(passwordEncoder.encode(request.getPassword()));
	        }
	
	        userRepository.save(user);
	
	        // 🏫 5. Update teacher specific fields
	        teacher.setDesignation(request.getDesignation());
	        teacher.setQualification(request.getQualification());
	        teacher.setSubject(request.getSubject());
	
	        teacherRepository.save(teacher);
	
	        return ApiResponse.<Void>builder()
	                .status(true)
	                .message("Teacher updated successfully")
	                .build();
	    }
	    @Override
	    @Transactional(readOnly = true)
	    public PageResponse<TeacherResponse> getAllTeachers(int page, int size) {
	
	        Pageable pageable = PageRequest.of(page, size);
	
	        Page<Teacher> teacherPage = teacherRepository.findAll(pageable);
	
	        List<TeacherResponse> content = teacherPage.getContent()
	        	    .stream()
	        	    .map((Teacher t) -> TeacherResponse.builder()
	        	        .id(t.getId())
	        	        .name(t.getUser() != null ? t.getUser().getName() : null)
	        	        .email(t.getUser() != null ? t.getUser().getEmail() : null)
	        	        .mobile(t.getUser() != null ? t.getUser().getMobile() : null)
	        	        .schoolId(t.getSchool() != null ? t.getSchool().getId() : null)
	        	        .designation(t.getDesignation())
	        	        .qualification(t.getQualification())
	        	        .subject(t.getSubject())
	        	        .status(t.getStatus())
	        	        .build()
	        	    )
	        	    .collect(Collectors.toList());
	
	        return PageResponse.<TeacherResponse>builder()
	            .content(content)
	            .pageNumber(teacherPage.getNumber())
	            .pageSize(teacherPage.getSize())
	            .totalPages(teacherPage.getTotalPages())
	            .totalElements(teacherPage.getTotalElements())
	            .isLast(teacherPage.isLast())
	            .build();
	    }
	    @Override
	    public ApiResponse<Void> deleteTeacher(Long id) {

	        Teacher teacher = teacherRepository.findById(id)
	                .orElseThrow(() ->
	                        new ResourseNotFoundException("Teacher not found"));

	        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();

	        if (principal.getRole() == RoleType.SCHOOL_ADMIN) {

	            SchoolAdmin schoolAdmin = schoolAdminRepository
	                    .findByUser_Id(principal.getUserId())
	                    .orElseThrow(() ->
	                            new ResourseNotFoundException("School admin not found"));

	            if (!teacher.getSchool().getId().equals(schoolAdmin.getSchool().getId())) {
	                throw new AccessDeniedException(
	                        "You can delete teacher only in your own school");
	            }
	        }

	        // 🔥 ADD THIS LINE (IMPORTANT FIX)
	        teacherClassRepository.deleteByTeacherId(id);

	        User user = teacher.getUser();

	        teacherRepository.delete(teacher);
	        userRepository.delete(user);

	        return ApiResponse.<Void>builder()
	                .status(true)
	                .message("Teacher deleted successfully")
	                .build();
	    }
	    @Override
	    public ApiResponse<Void> updateTeacherStatus(Long id) {

	        // 1. Teacher fetch
	        Teacher teacher = teacherRepository.findById(id)
	                .orElseThrow(() -> new ResourseNotFoundException("Teacher not found"));

	        // 2. Toggle status
	        if (teacher.getStatus() == TeacherStatus.ACTIVE) {
	            teacher.setStatus(TeacherStatus.INACTIVE);
	        } else {
	            teacher.setStatus(TeacherStatus.ACTIVE);
	        }

	        // 3. Save
	        teacherRepository.save(teacher);

	        return ApiResponse.<Void>builder()
	                .status(true)
	                .message("Teacher status updated successfully")
	                .build();
	    }    
	
	}