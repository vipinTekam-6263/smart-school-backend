package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.enums.AttendanceStatus;
import com.dollop.smartschoolbharat.enums.HomeworkStatus;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.AttendanceRepository;
import com.dollop.smartschoolbharat.repository.HomeworkRepository;
import com.dollop.smartschoolbharat.repository.NoticeRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.repository.TeacherRepository;
import com.dollop.smartschoolbharat.response.AdminDashboardDto;
import com.dollop.smartschoolbharat.service.interfaces.SchoolAdminDashboardService;

@Service
public class AdminDashboardServiceImpl implements SchoolAdminDashboardService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private HomeworkRepository homeworkRepository;

    @Autowired
    private NoticeRepository noticeRepository;

    @Override
    public AdminDashboardDto getDashboardCounts() {

        // 🔐 Security handled here (NO TOKEN PARAM)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new ResourseNotFoundException("User not authenticated");
        }

        String username = auth.getName();

        if (username == null) {
            throw new ResourseNotFoundException("Invalid user session");
        }

        LocalDate today = LocalDate.now();

        // =========================
        // =========================
        long totalStudents = studentRepository.countByIsDeletedFalse();

        // =========================
        // =========================
        long totalTeachers = teacherRepository.countByIsDeletedFalse();

        // =========================
        // =========================
        long presentToday = attendanceRepository
                .countByAttendanceDateAndStatus(today, AttendanceStatus.PRESENT);

        long absentToday = attendanceRepository
                .countByAttendanceDateAndStatus(today, AttendanceStatus.ABSENT);

        long totalAttendanceToday = presentToday + absentToday;

        // =========================
        // =========================
        long pendingHomework = homeworkRepository
                .countByStatusAndIsActiveTrue(HomeworkStatus.PENDING);

        // =========================
       
        // =========================
        long activeNotices = noticeRepository.countByIsActiveTrue();

        // =========================
        // =========================
        if (totalStudents < 0 || totalTeachers < 0) {
            throw new ResourseNotFoundException("Invalid dashboard data");
        }

        // =========================
        // =========================
        return new AdminDashboardDto(
                totalStudents,
                totalTeachers,
                totalAttendanceToday,
                presentToday,
                absentToday,
                pendingHomework,
                activeNotices
        );
    }
}