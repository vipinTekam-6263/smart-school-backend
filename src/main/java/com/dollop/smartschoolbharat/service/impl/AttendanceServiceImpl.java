package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.Attendance;
import com.dollop.smartschoolbharat.entity.Section;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.StudentClass;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.AttendanceRepository;
import com.dollop.smartschoolbharat.repository.SectionRepository;
import com.dollop.smartschoolbharat.repository.StudentClassRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.request.AttendanceMarkRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.attendanceresponceDto;
import com.dollop.smartschoolbharat.service.interfaces.AttendanceService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentClassRepository studentClassRepository;
    private final SectionRepository sectionRepository;
    private final StudentRepository studentRepository;

    // ================= MARK =================
    @Override
    public ApiResponse<Long> markAttendance(AttendanceMarkRequest request) {

        StudentClass studentClass = studentClassRepository.findById(request.getStudentClassId())
                .orElseThrow(() -> new ResourseNotFoundException("Student class not found"));

        // ✅ IMPORTANT FIX
        Section section = sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new ResourseNotFoundException("Section not found"));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourseNotFoundException("Student not found"));

        if (attendanceRepository.existsByStudentClassIdAndAttendanceDateAndIsDeletedFalse(
                request.getStudentClassId(),
                request.getAttendanceDate())) {

            throw new ResourseAlreadyExistsException("Attendance already marked");
        }
        

        Attendance attendance = Attendance.builder()
                .studentClass(studentClass)
                .section(section)     // 🔥 FIX
                .student(student)     // 🔥 FIX
                .attendanceDate(request.getAttendanceDate())
                .status(request.getStatus())
                .remarks(request.getRemarks())
                .build();

        Attendance saved = attendanceRepository.save(attendance);

        return ApiResponse.<Long>builder()
                .status(true)
                .message("Attendance marked successfully")
                .data(saved.getId())
                .build();
    }
    // ================= UPDATE =================
    @Override
    public ApiResponse<Void> updateAttendance(Long attendanceId, AttendanceMarkRequest request) {

        Attendance attendance = attendanceRepository
                .findByIdAndIsDeletedFalse(attendanceId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Attendance not found"));

        attendance.setStatus(request.getStatus());
        attendance.setRemarks(request.getRemarks());

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Attendance updated successfully")
                .build();
    }

    // ================= SECTION VIEW =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<attendanceresponceDto>> getSectionAttendance(
            Long sectionId,
            LocalDate date
    ) {

    	List<StudentClass> studentClasses;

    	if (sectionId == 0) {
    	    studentClasses = studentClassRepository.findAll();
    	} else {
    	    studentClasses = studentClassRepository.findBySection_Id(sectionId);
    	}
    	List<attendanceresponceDto> list = studentClasses.stream().map(sc -> {

    	    Attendance attendance = attendanceRepository
    	            .findByStudentClassIdAndAttendanceDateAndIsDeletedFalse(
    	                    sc.getId(), date
    	            )
    	            .orElse(null);

    	    Long studentId = sc.getStudent().getId();
    	    String studentName = sc.getStudent().getUser().getName();
    	    String rollNumber = sc.getStudent().getRollNo();

    	    return attendanceresponceDto.builder()
    	            .studentClassId(sc.getId())
    	            .studentId(studentId)
    	            .studentName(studentName)
    	            .rollNumber(rollNumber)
    	            .attendanceDate(date)
    	            .status(attendance != null ? attendance.getStatus().name() : "PRESENT")
    	            .remarks(attendance != null ? attendance.getRemarks() : "")
    	            .build();

    	}).toList();
    	return ApiResponse.<List<attendanceresponceDto>>builder()
                .status(true)
                .message("Section attendance fetched successfully")
                .data(list)
                .build();
    }
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<attendanceresponceDto>> getStudentMonthlyAttendance(
            Long studentClassId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        List<attendanceresponceDto> list =
                attendanceRepository
                        .findByStudentClassIdAndAttendanceDateBetweenAndIsDeletedFalse(
                                studentClassId,
                                startDate,
                                endDate
                        )
                        .stream()
                        .map(a -> attendanceresponceDto.builder()
                                .id(a.getId())
                                .attendanceDate(a.getAttendanceDate())
                                .status(a.getStatus().name())
                                .remarks(a.getRemarks())
                                .studentClassId(a.getStudentClass().getId())
                                .build()
                        )
                        .toList();

        return ApiResponse.<List<attendanceresponceDto>>builder()
                .status(true)
                .message("Student attendance fetched successfully")
                .data(list)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<attendanceresponceDto>> getStudentMonthlyReport(
            Long studentClassId,
            int year,
            int month
    ) {

        YearMonth ym = YearMonth.of(year, month);

        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<attendanceresponceDto> list =
                attendanceRepository
                        .findByStudentClassIdAndAttendanceDateBetweenAndIsDeletedFalse(
                                studentClassId,
                                start,
                                end
                        )
                        .stream()
                        .map(a -> attendanceresponceDto.builder()
                                .id(a.getId())
                                .attendanceDate(a.getAttendanceDate())
                                .status(a.getStatus().name())
                                .remarks(a.getRemarks())
                                .studentClassId(
                                        a.getStudentClass() != null
                                                ? a.getStudentClass().getId()
                                                : null
                                )
                                .build()
                        )
                        .toList();

        return ApiResponse.<List<attendanceresponceDto>>builder()
                .status(true)
                .message("Monthly report fetched")
                .data(list)
                .build();
    }
    @Override
    public ApiResponse<Void> deleteAttendance(Long attendanceId) {

        Attendance attendance = attendanceRepository
                .findByIdAndIsDeletedFalse(attendanceId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Attendance not found"));

        attendance.setIsDeleted(true);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Attendance deleted successfully")
                .build();
    }

	@Override
	public ApiResponse<Void> markBulkAttendance(List<AttendanceMarkRequest> request) {
		 for (AttendanceMarkRequest requests : request) {

		        StudentClass studentClass = studentClassRepository
		                .findById(requests.getStudentClassId())
		                .orElseThrow(() ->
		                        new ResourseNotFoundException("Student class not found")
		                );

		        boolean exists = attendanceRepository
		                .existsByStudentClassIdAndAttendanceDateAndIsDeletedFalse(
		                        requests.getStudentClassId(),
		                        requests.getAttendanceDate()
		                );

		        if (exists) {
		            throw new IllegalStateException("Attendance already exists");
		        }

		        Attendance attendance = Attendance.builder()
		                .studentClass(studentClass)
		                .attendanceDate(requests.getAttendanceDate())
		                .status(requests.getStatus())
		                .remarks(requests.getRemarks())
		                .build();

		        attendanceRepository.save(attendance);
		    }

		    return ApiResponse.<Void>builder()
		            .status(true)
		            .message("Bulk attendance marked successfully")
		            .build();
	}
}