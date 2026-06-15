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

import com.dollop.smartschoolbharat.entity.AcademicYear;
import com.dollop.smartschoolbharat.entity.RegistrationToken;
import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.SchoolAdmin;
import com.dollop.smartschoolbharat.entity.SchoolClass;
import com.dollop.smartschoolbharat.entity.Section;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.StudentClass;
import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.enums.StudentStatus;
import com.dollop.smartschoolbharat.enums.UserStatus;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.AcademicYearRepository;
import com.dollop.smartschoolbharat.repository.RegistrationTokenRepository;
import com.dollop.smartschoolbharat.repository.SchoolAdminRepository;
import com.dollop.smartschoolbharat.repository.SchoolClassRepository;
import com.dollop.smartschoolbharat.repository.SchoolRepository;
import com.dollop.smartschoolbharat.repository.SectionRepository;
import com.dollop.smartschoolbharat.repository.StudentClassRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.request.StudentRegistrationRequest;
import com.dollop.smartschoolbharat.request.StudentVerifyOtpRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.StudentResponse;
import com.dollop.smartschoolbharat.security.CustomUserDetails;
import com.dollop.smartschoolbharat.service.interfaces.OtpService;
import com.dollop.smartschoolbharat.service.interfaces.StudentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final SchoolRepository schoolRepository;
    private final SchoolAdminRepository schoolAdminRepository;
    private final UserRepository userRepository;
    private final RegistrationTokenRepository registrationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final SectionRepository sectionRepository;
    private final StudentClassRepository studentClassRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AcademicYearRepository academicYearRepository;
//    private final SimpMessagingTemplate template;

    // ================= REGISTER =================

    @Override
    public ApiResponse<Void> registerStudent(StudentRegistrationRequest request) {

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new ResourseNotFoundException("School not found"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();

        if (principal.getRole() == RoleType.SCHOOL_ADMIN) {

            SchoolAdmin admin = schoolAdminRepository
                    .findByUser_IdAndIsDeletedFalse(principal.getUserId())
                    .orElseThrow(() -> new ResourseNotFoundException("School admin not found"));

            if (!admin.getSchool().getId().equals(request.getSchoolId())) {
                throw new AccessDeniedException("You can create student only in your own school");
            }
        }

        if (userRepository.findByEmailOrMobile(request.getEmail(), request.getMobile()).isPresent()) {
            throw new ResourseAlreadyExistsException("User already exists");
        }

        registrationTokenRepository.findByEmail(request.getEmail())
                .ifPresent(registrationTokenRepository::delete);

        String otp = otpService.generateOtp();

        RegistrationToken token = RegistrationToken.builder()
                .name(request.getName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(RoleType.STUDENT)
                .schoolId(request.getSchoolId())
                .otpHash(passwordEncoder.encode(otp))
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .attemptCount(0)
                .build();

        registrationTokenRepository.save(token);

        otpService.sendOtp(request.getEmail(), otp);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("OTP sent for Student verification")
                .build();
    }

    // ================= VERIFY =================
    @Transactional
    @Override
    public ApiResponse<Void> verifyStudent(StudentVerifyOtpRequest request) {

        RegistrationToken token = registrationTokenRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->new ResourseNotFoundException("Registration not found"));

        if (!passwordEncoder.matches(request.getOtp(), token.getOtpHash())) {
            throw new RuntimeException("Invalid OTP");
        }

        School school = schoolRepository.findById(token.getSchoolId())
                .orElseThrow(() -> new ResourseNotFoundException("School not found"));

        SchoolClass schoolClass = schoolClassRepository
                .findById(request.getStudentClassId())
                .orElseThrow(() -> new ResourseNotFoundException("Class not found"));

        Section section = sectionRepository
                .findByIdAndIsDeletedFalse(request.getSectionId())
                .orElseThrow(() -> new ResourseNotFoundException("Section not found"));

        AcademicYear academicYear = academicYearRepository
                .findById(request.getAcademicYearId())
                .orElseThrow(() -> new ResourseNotFoundException("Academic year not found"));
        if (academicYear == null) {
            System.out.println("❌ Academic Year is NULL");
        } else {
            System.out.println("🔥 REQUEST ACADEMIC YEAR ID = " + request.getAcademicYearId());
            System.out.println("🔥 ACADEMIC YEAR ENTITY = " + academicYear);
        }
        User user = User.builder()
        	    .name(token.getName())
        	    .email(token.getEmail())
        	    .mobile(token.getMobile())
        	    .password(token.getPassword())
        	    .role(RoleType.STUDENT)
        	    .status(UserStatus.ACTIVE)
        	    .school(school)   // 🔥 ADD THIS LINE
        	    .build();

        userRepository.save(user);
//        template.convertAndSend("/topic/dashboard", "UPDATE_STATS");

        Student student = Student.builder()
                .user(user)
                .school(school)
                .schoolClass(schoolClass)
                .section(section)
                .admissionNo("ADM" + System.currentTimeMillis())
                .rollNo("R" + System.currentTimeMillis())
                .gender(request.getGender())
                .status(StudentStatus.ACTIVE)
                .academicYear(academicYear)
                .build();
        System.out.println(request.getAcademicYearId());
        System.out.println("REQ academicYearId = " + request.getAcademicYearId());
        System.out.println("ACADEMIC YEAR ENTITY = " + academicYear);
        studentRepository.save(student);
        
        StudentClass sc = StudentClass.builder()
                .student(student)
                .section(section)
                .schoolClass(schoolClass)   // add this
                .school(school)
                .academicYear(academicYear) // add this (MAIN FIX)
                .rollNo(student.getRollNo())
                .isCurrent(true)
                .build();

        studentClassRepository.save(sc);
        if (sc.getId() == null) {
            throw new RuntimeException("StudentClass not saved properly");
        }
        registrationTokenRepository.delete(token);
 
        System.out.println("Student ID: " + student.getId());
        System.out.println("Saving StudentClass: " + sc);
        return ApiResponse.<Void>builder()
                .status(true)
                .message("Student registered successfully")
                .build();
    }	
    @Override
    public Page<StudentResponse> getStudents(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();

        Page<Student> studentPage;

        if (principal.getRole() == RoleType.SCHOOL_ADMIN) {

            SchoolAdmin admin = schoolAdminRepository
                    .findByUser_IdAndIsDeletedFalse(principal.getUserId())
                    .orElseThrow(() -> new ResourseNotFoundException("School admin not found"));

            studentPage = studentRepository
                    .findBySchool_IdAndIsDeletedFalse(
                            admin.getSchool().getId(),
                            pageable);

        } else {
            // SUPER_ADMIN
            studentPage = studentRepository
                    .findByIsDeletedFalse(pageable);
        }

        return studentPage.map(this::mapToResponse);
    }
    
    private StudentResponse mapToResponse(Student student) {

        StudentClass sc = studentClassRepository
                .findByStudent_IdAndIsCurrentTrue(student.getId())
                .orElse(null);

        String className = (sc != null && sc.getSchoolClass() != null)
                ? sc.getSchoolClass().getName()
                : null;

        String sectionName = (sc != null && sc.getSection() != null)
                ? sc.getSection().getName()
                : null;

        return StudentResponse.builder()
                .id(student.getId())
                .name(student.getUser().getName())
                .admissionNo(student.getAdmissionNo())
                .dob(student.getDob())
                .gender(student.getGender())
                .sectionId(student.getSection().getId())
                .schoolId(student.getSchool().getId())
                .rollNo(student.getRollNo())

                // 🔥 SAFE USE (IMPORTANT FIX)
                .studentClass(className)
                .section(sectionName)

                .status(student.getStatus())
                .userId(student.getUser().getId())
                .email(student.getUser().getEmail())
                .mobile(student.getUser().getMobile())
                .build();
    }

	@Override
	public ApiResponse<Void> updateStudent(Long id, StudentRegistrationRequest request) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	    CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();

	    Student student = studentRepository.findById(id)
	            .orElseThrow(() -> new ResourseNotFoundException("Student not found"));

	    School school = schoolRepository.findById(request.getSchoolId())
	            .orElseThrow(() -> new ResourseNotFoundException("School not found"));

	    // ================= ROLE CHECK =================
	    if (principal.getRole() == RoleType.SCHOOL_ADMIN) {

	        SchoolAdmin admin = schoolAdminRepository
	                .findByUser_IdAndIsDeletedFalse(principal.getUserId())
	                .orElseThrow(() -> new ResourseNotFoundException("School admin not found"));

	        if (!admin.getSchool().getId().equals(request.getSchoolId())) {
	            throw new AccessDeniedException("You can update student only in your own school");
	        }
	    }

	    // ================= DUPLICATE CHECK =================
	    userRepository.findByEmailOrMobile(request.getEmail(), request.getMobile())
	            .ifPresent(existing -> {
	                if (!existing.getId().equals(student.getUser().getId())) {
	                    throw new ResourseAlreadyExistsException("Email or mobile already used");
	                }
	            });

	    // ================= UPDATE USER =================
	    User user = student.getUser();
	    user.setName(request.getName());
	    user.setEmail(request.getEmail());
	    user.setMobile(request.getMobile());

	    if (request.getPassword() != null && !request.getPassword().isEmpty()) {
	        user.setPassword(passwordEncoder.encode(request.getPassword()));
	    }

	    userRepository.save(user);
//        template.convertAndSend("/topic/dashboard", "UPDATE_STATS");

	    // ================= UPDATE STUDENT =================
	    student.setSchool(school);

	    studentRepository.save(student);

	    return ApiResponse.<Void>builder()
	            .status(true)
	            .message("Student updated successfully")
	            .build();
	}
	 @Override
	    public void deleteStudent(Long id) {

	        Student student = studentRepository.findById(id)
	                .orElseThrow(() -> new ResourseNotFoundException("Student not found with id: " + id));

	        studentRepository.delete(student);
//	        template.convertAndSend("/topic/dashboard", "UPDATE_STATS");

	    }

	@Override
	public long getActiveStudentsCount() {
		        return studentRepository.countByIsDeletedFalse();
		    
	}
}