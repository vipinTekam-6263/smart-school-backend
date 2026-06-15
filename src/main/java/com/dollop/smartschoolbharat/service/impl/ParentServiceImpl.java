package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.ExamSchedule;
import com.dollop.smartschoolbharat.entity.Marks;
import com.dollop.smartschoolbharat.entity.Notice;
import com.dollop.smartschoolbharat.entity.Parent;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.StudentClass;
import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.NoticeTarget;
import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.enums.UserStatus;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.ExamScheduleRepository;
import com.dollop.smartschoolbharat.repository.MarksRepository;
import com.dollop.smartschoolbharat.repository.NoticeRepository;
import com.dollop.smartschoolbharat.repository.ParentRepository;
import com.dollop.smartschoolbharat.repository.StudentClassRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.request.ParentRegistrationRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.MarksDto;
import com.dollop.smartschoolbharat.response.ParentDashboardResponse;
import com.dollop.smartschoolbharat.response.ParentResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.ParentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ParentServiceImpl implements ParentService {

    private final ParentRepository parentRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final NoticeRepository noticeRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final MarksRepository marksRepository;
    private final StudentClassRepository studentClassRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    // ================= CREATE =================
    @Override
    public ApiResponse<Long> createParent(ParentRegistrationRequest request) {

        // ✅ check duplicate by email (better than userId now)
        if (userRepository.findByEmailIgnoreCase(request.getEmail()).isPresent()) {
            throw new IllegalStateException("User already exists with this email");
        }

        // ✅ get student
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourseNotFoundException("Student not found"));

        // ✅ create NEW USER (PARENT)
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(RoleType.PARENT)
                .status(UserStatus.ACTIVE)
                .build();

        user = userRepository.save(user);

        // ✅ create parent
        Parent parent = Parent.builder()
                .user(user)
                .student(student)
                .occupation(request.getOccupation())
                .address(request.getAddress())
                .build();

        Parent saved = parentRepository.save(parent);
        student.setParent(saved);

        return ApiResponse.<Long>builder()
                .status(true)
                .message("Parent created successfully")
                .data(saved.getId())
                .build();
    }
    // ================= GET BY ID =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ParentResponseDTO> getParentById(Long parentId) {

        Parent parent = parentRepository.findByIdAndIsDeletedFalse(parentId)
                .orElseThrow(() -> new ResourseNotFoundException("Parent not found"));

        User user = parent.getUser();

        ParentResponseDTO dto = ParentResponseDTO.builder()
                .parentId(parent.getId())
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .occupation(parent.getOccupation())
                .address(parent.getAddress())
                .role("PARENT")
                .status(user.getStatus().name())  // Enum → String
                .build();

        return ApiResponse.<ParentResponseDTO>builder()  // ✅ Fixed generic
                .status(true)
                .message("Parent fetched successfully")
                .data(dto)  // ✅ DTO pass kiya
                .build();
    }

    // ================= GET BY USER ID =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ParentResponseDTO> getParentByUserId(Long userId) {

        Parent parent = parentRepository.findByUser_IdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new ResourseNotFoundException("Parent not found"));
        User user = parent.getUser();
        ParentResponseDTO dto = ParentResponseDTO.builder()
                .parentId(parent.getId())
                .userId(parent.getUser().getId())
                .name(user.getName())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .occupation(parent.getOccupation())
                .address(parent.getAddress())
                .role("PARENT")
                .status(user.getStatus().name())  
                .build();
        return ApiResponse.<ParentResponseDTO>builder()
                .status(true)
                .message("Parent fetched successfully")
                .data(dto)
                .build();
    }

    // ================= SOFT DELETE =================
    @Override
    public ApiResponse<Void> deactivateParent(Long parentId) {

        Parent parent = parentRepository.findByIdAndIsDeletedFalse(parentId)
                .orElseThrow(() -> new ResourseNotFoundException("Parent not found"));

        parent.setIsDeleted(true);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Parent deactivated successfully")
                .build();
    }

    // ================= DASHBOARD =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ParentDashboardResponse> getParentDashboard(
            Long studentId,
            Long academicYearId
    ) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourseNotFoundException("Student not found"));

        StudentClass studentClass = studentClassRepository
                .findByStudent_IdAndIsDeletedFalse(studentId)
                .orElseThrow(() -> new ResourseNotFoundException("Student class mapping not found"));

        // ================= NOTICE =================
        LocalDate today = LocalDate.now();

        List<Notice> notices = noticeRepository
                .findBySchool_IdAndNoticeForInAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIsDeletedFalse(
                        student.getSchool().getId(),
                        List.of(NoticeTarget.ALL, NoticeTarget.PARENT),
                        today,
                        today
                );

        String latestNoticeTitle = notices.isEmpty() ? null : notices.get(0).getTitle();

        // ================= EXAMS =================
        List<ExamSchedule> exams = examScheduleRepository
                .findBySchoolClass_IdAndSection_IdAndAcademicYear_IdAndIsDeletedFalse(
                        studentClass.getSchoolClass().getId(),
                        studentClass.getSection().getId(),
                        academicYearId
                );

        String upcomingExamName = exams.isEmpty() ? null : exams.get(0).getExamType().name();
        LocalDate upcomingExamDate = exams.isEmpty() ? null : exams.get(0).getExamDate();

        // ================= MARKS =================
        List<Marks> marksList = marksRepository
                .findByStudent_IdAndAcademicYear_IdAndIsDeletedFalse(studentId, academicYearId);
        List<MarksDto> marksDtos = marksList.stream()
                .map(m -> MarksDto.builder()
                        .id(m.getId())
                        .subjectName(
                                m.getExamSchedule() != null
                                        ? m.getExamSchedule().getSubject()
                                        : null
                        )
                        .marksObtained(m.getMarksObtained())
                        .maxMarks(
                                m.getExamSchedule() != null
                                        ? m.getExamSchedule().getMaxMarks()
                                        : null
                        )
                        .build()
                )
                .collect(Collectors.toList());

        int totalSubjects = marksList.size();

        double averageMarks = marksList.stream()
                .filter(m -> m.getMarksObtained() != null)
                .mapToInt(Marks::getMarksObtained)
                .average()
                .orElse(0.0);

        // ================= RESPONSE =================
        ParentDashboardResponse response = ParentDashboardResponse.builder()
                .studentName(student.getUser().getName())
                .className(studentClass.getSchoolClass().getName())
                .sectionName(studentClass.getSection().getName())

                .latestNoticeTitle(latestNoticeTitle)
                .upcomingExamName(upcomingExamName)
                .upcomingExamDate(upcomingExamDate)

                .totalSubjects(totalSubjects)
                .averageMarks(averageMarks)

                // ✅ FIXED
                .results(marksDtos)

                .build();

        return ApiResponse.<ParentDashboardResponse>builder()
                .status(true)
                .message("Parent dashboard fetched successfully")
                .data(response)
                .build();
    }
}