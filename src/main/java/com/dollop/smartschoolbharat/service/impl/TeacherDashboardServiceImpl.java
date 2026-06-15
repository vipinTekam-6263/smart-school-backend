package com.dollop.smartschoolbharat.service.impl;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.Notice;
import com.dollop.smartschoolbharat.entity.Teacher;
import com.dollop.smartschoolbharat.repository.AttendanceRepository;
import com.dollop.smartschoolbharat.repository.ExamScheduleRepository;
import com.dollop.smartschoolbharat.repository.HomeworkRepository;
import com.dollop.smartschoolbharat.repository.NoticeRepository;
import com.dollop.smartschoolbharat.repository.TeacherRepository;
import com.dollop.smartschoolbharat.response.ExamDto;
import com.dollop.smartschoolbharat.response.HomeworkDto;
import com.dollop.smartschoolbharat.response.NoticeResponse;
import com.dollop.smartschoolbharat.response.TeacherDashboardResponseDto;
import com.dollop.smartschoolbharat.response.attendanceresponceDto;
import com.dollop.smartschoolbharat.service.interfaces.TeacherDashboardService;

import jakarta.transaction.Transactional;
@Service
@Transactional
public class TeacherDashboardServiceImpl implements TeacherDashboardService{
	@Autowired
    private  TeacherRepository teacherRepository;
	@Autowired
	private  HomeworkRepository homeworkRepository;
	@Autowired
	private  ExamScheduleRepository examRepository;
	@Autowired
	private  NoticeRepository noticeRepository;
	@Autowired
	private  AttendanceRepository attendanceRepository;
    
	@Override
	public TeacherDashboardResponseDto getDashboard() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        Teacher teacher = teacherRepository.findByUser_Email(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // 🔐 STEP 3: Extract IDs
        Long schoolId = teacher.getSchool().getId();
        Long sectionId = teacher.getSection() != null ? teacher.getSection().getId() : null;
        Long classId = teacher.getSection() != null ? teacher.getSection().getSchoolClass().getId() : null;

        
        
        List<HomeworkDto> homeworkList =
                homeworkRepository.findByTeacher_IdAndIsActiveTrue(teacher.getId())
                        .stream()
                        .map(hw -> HomeworkDto.builder()
                                .id(hw.getId())
                                .subject(hw.getSubject())
                                .description(hw.getDescription())
                                .dueDate(hw.getDueDate())
                                .remainingDays(
                                        java.time.temporal.ChronoUnit.DAYS.between(
                                                java.time.LocalDate.now(),
                                                hw.getDueDate()
                                        )
                                )
                                .build())
                        .toList();
        
        // exam 
        
        List<ExamDto> examList =
                examRepository.findBySchoolClass_IdAndSection_Id(classId, sectionId)
                        .stream()
                        .map(exam -> ExamDto.builder()
                                .subject(exam.getSubject())
                                .examDate(exam.getExamDate())
                                .startTime(exam.getStartTime())
                                .endTime(exam.getEndTime())
                                .maxMarks(exam.getMaxMarks())
                                .build())
                        .toList();
        
        //notice 
        
        List<NoticeResponse> noticeList =
                noticeRepository.findBySchool_IdAndIsActiveTrue(schoolId)
                .stream()
                
                .collect(Collectors.toMap(
                        Notice::getId,
                        Function.identity(),
                        (a, b) -> a
                ))
                .values()
                .stream()
                        .map(n -> NoticeResponse.builder()
                                .id(n.getId())
                                .schoolId(n.getSchool().getId())
                                .schoolName(n.getSchool().getSchoolName())
                                .classId(n.getSchoolClass() != null ? n.getSchoolClass().getId() : null)
                                .className(n.getSchoolClass() != null ? n.getSchoolClass().getName() : null)
                                .sectionId(n.getSection() != null ? n.getSection().getId() : null)
                                .sectionName(n.getSection() != null ? n.getSection().getName() : null)
                                .title(n.getTitle())
                                .description(n.getDescription())
                                .noticeFor(n.getNoticeFor())
                                .isActive(n.getIsActive())
                                .startDate(n.getStartDate())
                                .endDate(n.getEndDate())
                                .build())
                        .collect(java.util.stream.Collectors.toList());
        
        
        
        List<attendanceresponceDto> attendanceList =
                attendanceRepository.findByStudentClass_IdAndAttendanceDate(
                        classId,
                        java.time.LocalDate.now()
                )
                .stream()
                .map(a -> attendanceresponceDto.builder()
                        .id(a.getId())
                        .attendanceDate(a.getAttendanceDate())
                        .status(a.getStatus().name())
                        .remarks(a.getRemarks())
                        .studentClassId(a.getStudentClass().getId())
                        .build())
                .toList();
        
        return TeacherDashboardResponseDto.builder()
                .teacherName(teacher.getUser().getName())
                .schoolName(teacher.getSchool().getSchoolName())
                .sectionName(teacher.getSection() != null ? teacher.getSection().getName() : null)

                .homeworkList(homeworkList)
                .examList(examList)
                .noticeList(noticeList)
                .attendanceList(attendanceList)

                .build();
        
        //homework fetching 

    }
	}


