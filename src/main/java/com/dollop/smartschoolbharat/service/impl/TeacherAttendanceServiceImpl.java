package com.dollop.smartschoolbharat.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.SchoolClass;
import com.dollop.smartschoolbharat.entity.Section;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.Teacher;
import com.dollop.smartschoolbharat.entity.TeacherAttendance;
import com.dollop.smartschoolbharat.enums.AttendanceStatus;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.SchoolClassRepository;
import com.dollop.smartschoolbharat.repository.SectionRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.repository.TeacherAttendanceRepository;
import com.dollop.smartschoolbharat.repository.TeacherRepository;
import com.dollop.smartschoolbharat.request.TeacherAttendanceRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.TeacherAttendanceResponse;
import com.dollop.smartschoolbharat.service.interfaces.TeacherAttendanceService;

@Service
public class TeacherAttendanceServiceImpl implements TeacherAttendanceService {

    @Autowired
    private TeacherAttendanceRepository attendanceRepo;
    @Autowired
    private TeacherRepository teacherRepo;
    @Autowired
    private SchoolClassRepository classRepo;
    @Autowired
    private SectionRepository sectionRepo;
    @Autowired
    private StudentRepository studentRepo;

    @Override
    public ApiResponse<List<TeacherAttendanceResponse>> markAttendance(TeacherAttendanceRequest request) {

        Teacher teacher = teacherRepo.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourseNotFoundException("Teacher not found"));
        SchoolClass schoolClass = classRepo.findById(request.getClassId())
                .orElseThrow(() -> new ResourseNotFoundException("Class not found"));
        Section section = sectionRepo.findById(request.getSectionId())
                .orElseThrow(() -> new ResourseNotFoundException("Section not found"));

        if (request.getStudentIds().size() != request.getStatuses().size()) {
            throw new ResourseAlreadyExistsException("Student IDs and Statuses list must be of same length");
        }

        List<TeacherAttendance> savedAttendances = new ArrayList<>();

        for (int i = 0; i < request.getStudentIds().size(); i++) {
            Long studentId = request.getStudentIds().get(i);
            AttendanceStatus status = request.getStatuses().get(i);

            Student student = studentRepo.findById(studentId)
                    .orElseThrow(() -> new ResourseNotFoundException("Student not found with id " + studentId));

            if (!student.getSchoolClass().getId().equals(schoolClass.getId()) ||
            	    !student.getSection().getId().equals(section.getId())) {

            	    throw new ResourseAlreadyExistsException(
            	            "Student " + studentId + " does not belong to the selected class/section"
            	    );
            	}

            // Check duplicate per student
            TeacherAttendance existing = attendanceRepo
                    .findByTeacherAndSchoolClassAndSectionAndStudentAndAttendanceDate(
                            teacher, schoolClass, section, student, request.getAttendanceDate())
                    .orElse(null);

            if (existing != null) {
                existing.setStatus(status);
                savedAttendances.add(attendanceRepo.save(existing));
            } else {
                TeacherAttendance attendance = TeacherAttendance.builder()
                        .teacher(teacher)
                        .schoolClass(schoolClass)
                        .section(section)
                        .student(student)
                        .attendanceDate(request.getAttendanceDate())
                        .status(status)
                        .build();
                savedAttendances.add(attendanceRepo.save(attendance));
            }
        }

        List<TeacherAttendanceResponse> responseList = savedAttendances.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ApiResponse.<List<TeacherAttendanceResponse>>builder()
                .data(responseList)
                .status(true)
                .message("Attendance saved/updated successfully")
                .build();
    }

    @Override
    public ApiResponse<List<TeacherAttendanceResponse>> getAttendanceByClass(Long classId, Long sectionId, Pageable pageable) {
        List<TeacherAttendanceResponse> list = attendanceRepo.findBySchoolClassIdAndSectionId(classId, sectionId, pageable)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ApiResponse.<List<TeacherAttendanceResponse>>builder()
                .data(list)
                .status(true)
                .message("Attendance list fetched")
                .build();
    }

    @Override
    public ApiResponse<Void> deleteAttendance(Long attendanceId) {
        TeacherAttendance attendance = attendanceRepo.findById(attendanceId)
                .orElseThrow(() -> new ResourseNotFoundException("Attendance record not found"));

        attendanceRepo.delete(attendance);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Attendance deleted successfully")
                .build();
    }

    // Mapper
    private TeacherAttendanceResponse mapToResponse(TeacherAttendance attendance) {
        return TeacherAttendanceResponse.builder()
                .id(attendance.getId())
                .teacherId(attendance.getTeacher().getId())
                .teacherName(attendance.getTeacher().getUser().getName())  
                .className(attendance.getSchoolClass().getName())
                .sectionId(attendance.getSection().getId())
                .sectionName(attendance.getSection().getName())
                .studentId(attendance.getStudent().getId())
                .studentName(attendance.getStudent().getUser().getName())
                .attendanceDate(attendance.getAttendanceDate())
                .status(attendance.getStatus())
                .build();
    }

	@Override
	public ApiResponse<TeacherAttendanceResponse> updateAttendance(Long attendanceId,
			TeacherAttendanceRequest request) {
		// TODO Auto-generated method stub
		return null;
	}
}