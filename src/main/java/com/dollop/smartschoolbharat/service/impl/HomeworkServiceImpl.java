package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.Homework;
import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.SchoolClass;
import com.dollop.smartschoolbharat.entity.Section;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.Teacher;
import com.dollop.smartschoolbharat.entity.TeacherClass;
import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.HomeworkStatus;
import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.exception.BadRequestException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.HomeworkRepository;
import com.dollop.smartschoolbharat.repository.SchoolClassRepository;
import com.dollop.smartschoolbharat.repository.SchoolRepository;
import com.dollop.smartschoolbharat.repository.SectionRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.repository.TeacherClassRepository;
import com.dollop.smartschoolbharat.repository.TeacherRepository;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.request.HomeworkRequest;
import com.dollop.smartschoolbharat.response.HomeworkDto;
import com.dollop.smartschoolbharat.service.interfaces.HomeworkService;

import jakarta.transaction.Transactional;
@Service
public class HomeworkServiceImpl implements HomeworkService {

    @Autowired
    private HomeworkRepository homeworkRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private TeacherClassRepository teacherClassRepository;

    // ================= GET ALL =================
    @Override
    public List<HomeworkDto> getHomework() {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository
                .findByEmailOrMobile(username, username)
                .orElseThrow(() -> new ResourseNotFoundException("User not found"));

        List<Homework> homeworkList;

        // ✅ PARENT
        if (user.getRole() == RoleType.PARENT) {

            Student student = studentRepository.findByUser_Id(user.getId())
                    .orElseThrow(() -> new ResourseNotFoundException("Student not found"));

            homeworkList = homeworkRepository
                    .findByClassSectionWithDetails(
                            student.getSchoolClass().getId(),
                            student.getSection().getId()
                    );
        }

        // ✅ TEACHER
        else if (user.getRole() == RoleType.TEACHER) {

            Teacher teacher = teacherRepository.findByUser_Id(user.getId())
                    .orElseThrow(() -> new ResourseNotFoundException("Teacher not found"));

            homeworkList = homeworkRepository
                    .findByTeacherWithDetails(teacher.getId());
        }

        // ✅ ADMIN
        else {
            homeworkList = homeworkRepository.findAllWithDetails();
        }

        return homeworkList.stream()
                .map(this::convertToResponse)
                .toList();
    }
    // ================= TEACHER =================
    @Override
    public List<HomeworkDto> getHomeworkByTeacher(Long teacherId) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User loggedInUser = userRepository
                .findByEmailOrMobile(username, username)
                .orElseThrow(() -> new ResourseNotFoundException("User not found"));

        if (loggedInUser.getRole() != RoleType.TEACHER) {
            throw new RuntimeException("Access Denied");
        }

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourseNotFoundException("Teacher not found"));

        if (!teacher.getUser().getId().equals(loggedInUser.getId())) {
            throw new RuntimeException("Access Denied");
        }

        List<Homework> homeworkList =
                homeworkRepository.findByTeacherWithDetails(teacherId);

        return homeworkList.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ================= CREATE =================
    @Transactional
    @Override
    public HomeworkDto createHomework(HomeworkRequest homeworkRequest) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository
                .findByEmailOrMobile(username, username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔐 Role check
        if (user.getRole() != RoleType.TEACHER) {
            throw new RuntimeException("Only teacher can create homework");
        }

        // 🔍 Teacher fetch
        Teacher teacher = teacherRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // 🔥 TeacherClass mapping
        TeacherClass teacherClass = teacherClassRepository
                .findFirstByTeacher_IdAndIsDeletedFalse(teacher.getId())
                .orElseThrow(() -> new RuntimeException("Teacher not assigned to any class"));

        Section section = teacherClass.getSection();
        SchoolClass schoolClass = teacherClass.getSchoolClass();
        School school = teacherClass.getSchool();

        // ❗ Safety check
        if (section == null || schoolClass == null || school == null) {
            throw new RuntimeException("Invalid teacher class mapping");
        }

        // 🛑 ✅ DATE VALIDATION (NEW FIX)
        if (homeworkRequest.getDueDate() != null &&
                homeworkRequest.getDueDate().isBefore(LocalDate.now())) {

            throw new BadRequestException("Due date cannot be  write the homework");
        }

        // 🧱 Create Homework
        Homework homework = new Homework();

        homework.setTeacher(teacher);
        homework.setSection(section);
        homework.setSchoolClass(schoolClass);
        homework.setSchool(school);

        homework.setSubject(homeworkRequest.getSubject());
        homework.setDescription(homeworkRequest.getDescription());
        homework.setDueDate(homeworkRequest.getDueDate());
        homework.setIsActive(true);

        // 💾 Save
        Homework saved = homeworkRepository.save(homework);

        // 📅 Remaining days
        long daysLeft = 0;
        if (saved.getDueDate() != null) {
            daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), saved.getDueDate());
        }

        // 📤 Response
        return HomeworkDto.builder()
                .id(saved.getId())
                .subject(saved.getSubject())
                .description(saved.getDescription())
                .dueDate(saved.getDueDate())
                .remainingDays(daysLeft)
                .className(schoolClass.getName())
                .sectionName(section.getName())
                .teacherName(teacher.getUser().getName())
                .build();
    }

    // ================= DTO =================
    private HomeworkDto convertToResponse(Homework hw) {

        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), hw.getDueDate());

        return HomeworkDto.builder()
                .id(hw.getId())
                .subject(hw.getSubject())
                .description(hw.getDescription())
                .dueDate(hw.getDueDate())
                .remainingDays(daysLeft)
                .className(hw.getSchoolClass().getName())
                .sectionName(hw.getSection().getName())
                .teacherName(hw.getTeacher().getUser().getName())
                .build();
    }

	@Override
	public long getPendingHomeworkCount(Long teacherId) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();

	    User user = userRepository
	            .findByEmailOrMobile(username, username)
	            .orElseThrow(() -> new ResourseNotFoundException("User not found"));

	    if (user.getRole() != RoleType.TEACHER) {
	        throw new RuntimeException("Access Denied");
	    }

	    Teacher teacher = teacherRepository.findById(teacherId)
	            .orElseThrow(() -> new ResourseNotFoundException("Teacher not found"));

	    if (!teacher.getUser().getId().equals(user.getId())) {
	        throw new RuntimeException("Access Denied");
	    }

	    return homeworkRepository.countByTeacher_IdAndDueDateGreaterThanEqualAndIsActiveTrue(
	            teacherId, LocalDate.now()
	    );
	}

	@Override
	public void submitHomework(Long homeworkId) {
		 Homework hw = homeworkRepository.findById(homeworkId)
		            .orElseThrow(() -> new ResourseNotFoundException("Homework not found"));

		    if (hw.getStatus() == HomeworkStatus.SUBMITTED) {
		        throw new RuntimeException("Homework already submitted");
		    }

		    if (hw.getDueDate().isBefore(LocalDate.now())) {
		        throw new RuntimeException("Submission time is over");
		    }

		    hw.setStatus(HomeworkStatus.SUBMITTED);

		    homeworkRepository.save(hw);		
	}

	@Override
	public List<HomeworkDto> getHomeworkByTeacherUsername(String username) {
		 Teacher teacher = teacherRepository.findByUser_Email(username)
		            .orElseThrow(() -> new RuntimeException("Teacher not found"));

		    List<Homework> homeworkList =
		            homeworkRepository.findByTeacherWithDetails(teacher.getId());

		    return homeworkList.stream()
		            .map(this::convertToResponse)
		            .toList();
	}
	
	@Override
	public void deleteHomework(Long homeworkId) {

	    // 🔐 logged-in user
	    String username = SecurityContextHolder.getContext().getAuthentication().getName();

	    User user = userRepository.findByEmailOrMobile(username, username)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    // ❌ only teacher allowed (optional check)
	    if (user.getRole() != RoleType.TEACHER) {
	        throw new RuntimeException("Only teacher can delete homework");
	    }

	    // 📚 fetch homework
	    Homework hw = homeworkRepository.findById(homeworkId)
	            .orElseThrow(() -> new RuntimeException("Homework not found"));

	    // 🔐 ownership check (important security)
	    if (!hw.getTeacher().getUser().getId().equals(user.getId())) {
	        throw new RuntimeException("Access Denied");
	    }

	    // 🗑 soft delete (recommended)
	    hw.setIsActive(false);

	    homeworkRepository.save(hw);

	    // OR HARD DELETE (if you want)
	    // homeworkRepository.delete(hw);
	}
}