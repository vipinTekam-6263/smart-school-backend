package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.Attendance;
import com.dollop.smartschoolbharat.entity.Homework;
import com.dollop.smartschoolbharat.entity.Parent;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.repository.AttendanceRepository;
import com.dollop.smartschoolbharat.repository.ExamScheduleRepository;
import com.dollop.smartschoolbharat.repository.HomeworkRepository;
import com.dollop.smartschoolbharat.repository.NoticeRepository;
import com.dollop.smartschoolbharat.repository.ParentRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.response.ExamDto;
import com.dollop.smartschoolbharat.response.HomeworkDto;
import com.dollop.smartschoolbharat.response.NoticeResponse;
import com.dollop.smartschoolbharat.response.ParentDashboardResponse;
import com.dollop.smartschoolbharat.response.StudentMiniResponseDto;
import com.dollop.smartschoolbharat.service.interfaces.ParentDashboardService;
import com.dollop.smartschoolbharat.util.JwtUtils;

@Service
public class ParentDashboardServiceImpl implements ParentDashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ParentRepository parentsRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private HomeworkRepository homeworkRepository;

    @Autowired
    private NoticeRepository noticeRepository;

    @Autowired
    private ExamScheduleRepository examScheduleRepository;

    @Override
    @Transactional(readOnly = true)
    public ParentDashboardResponse getParentDashboard(String token) {

        String username = jwtUtils.getUsername(token);

        User user = userRepository.findByEmailOrMobile(username, username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Parent parent = parentsRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Parent not found"));

        List<Student> students = studentRepository.findByParent(parent);

        if (students == null || students.isEmpty()) {
            throw new RuntimeException("No students mapped to this parent");
        }

        Student firstStudent = students.get(0);

        List<StudentMiniResponseDto> studentDtos = new ArrayList<>();

        int totalPresent = 0;
        int totalAbsent = 0;

        int totalHomework = 0;
        int pendingHomework = 0;

        List<NoticeResponse> noticeDtos = new ArrayList<>();
        List<ExamDto> examDtos = new ArrayList<>();

        List<HomeworkDto> allHomeworkDtos = new ArrayList<>();

        // ================= LOOP =================
        for (Student student : students) {

            StudentMiniResponseDto dto = new StudentMiniResponseDto();
            dto.setStudentId(student.getId());
            dto.setStudentName(student.getUser().getName());
            dto.setAdmissionNo(student.getAdmissionNo());
            dto.setRollNo(student.getRollNo());
            dto.setClassName(student.getSchoolClass().getName());
            dto.setSectionName(student.getSection().getName());

            studentDtos.add(dto);

            // 🔹 Attendance
            List<Attendance> attendanceList =
                    attendanceRepository.findByStudentClassId(student.getSchoolClass().getId());

            for (Attendance att : attendanceList) {
                if ("PRESENT".equals(att.getStatus().name())) {
                    totalPresent++;
                } else {
                    totalAbsent++;
                }
            }

            // 🔹 Homework
            List<Homework> homeworkList =
                    homeworkRepository.findBySchoolClassAndSection(
                            student.getSchoolClass(),
                            student.getSection()
                    );

            totalHomework += homeworkList.size();

            for (Homework hw : homeworkList) {

                if (hw.getDueDate() != null &&
                        hw.getDueDate().isAfter(LocalDate.now())) {
                    pendingHomework++;
                }

                HomeworkDto homeworkDto = new HomeworkDto();
                homeworkDto.setId(hw.getId());
                homeworkDto.setSubject(hw.getSubject());
                homeworkDto.setDescription(hw.getDescription());

                if (hw.getDueDate() != null) {
                    homeworkDto.setDueDate(hw.getDueDate());
                    long daysLeft = java.time.temporal.ChronoUnit.DAYS
                            .between(LocalDate.now(), hw.getDueDate());

                    homeworkDto.setRemainingDays(daysLeft);
                }

                allHomeworkDtos.add(homeworkDto);
            }
        }

        // ================= NOTICE =================
        List<com.dollop.smartschoolbharat.entity.Notice> notices =
                noticeRepository.findBySchoolAndIsActiveTrueOrderByStartDateDesc(
                        firstStudent.getSchool()
                );

        int limit = Math.min(5, notices.size());

        for (int i = 0; i < limit; i++) {

            var notice = notices.get(i);

            NoticeResponse dto = new NoticeResponse();
            dto.setTitle(notice.getTitle());
            dto.setDescription(notice.getDescription());
            dto.setStartDate(notice.getStartDate());
            dto.setEndDate(notice.getEndDate());

            noticeDtos.add(dto);
        }

        // ================= EXAMS =================
        for (Student student : students) {

            List<com.dollop.smartschoolbharat.entity.ExamSchedule> exams =
                    examScheduleRepository
                            .findBySchoolClassAndSectionAndExamDateAfterOrderByExamDateAsc(
                                    student.getSchoolClass(),
                                    student.getSection(),
                                    LocalDate.now()
                            );

            for (var exam : exams) {

                if (examDtos.size() >= 5) break;

                ExamDto examDto = new ExamDto();
                examDto.setSubject(exam.getSubject());
                examDto.setExamDate(exam.getExamDate());
                examDto.setStartTime(exam.getStartTime());
                examDto.setEndTime(exam.getEndTime());
                examDto.setMaxMarks(exam.getMaxMarks());

                examDtos.add(examDto);
            }

            if (examDtos.size() >= 5) break;
        }

        // ================= PERCENTAGE =================
        int totalDays = totalPresent + totalAbsent;

        double percentage = totalDays == 0 ? 0 :
                (totalPresent * 100.0) / totalDays;

        // ================= RESPONSE =================
        return ParentDashboardResponse.builder()

                .studentName(firstStudent.getUser().getName())
                .className(firstStudent.getSchoolClass().getName())
                .sectionName(firstStudent.getSection().getName())
                .rollNo(firstStudent.getRollNo())

                .presentDays((long) totalPresent)
                .absentDays((long) totalAbsent)
                .attendancePercentage(percentage)

                // ✅ FIXED HOMEWORK
                .homeworks(allHomeworkDtos)

                .exams(examDtos)
                .notices(noticeDtos)

                .build();
    }
}