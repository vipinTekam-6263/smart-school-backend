package com.dollop.smartschoolbharat.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.dollop.smartschoolbharat.entity.*;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.*;
import com.dollop.smartschoolbharat.request.TeacherClassAssignRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.TeacherClassResponse;
import com.dollop.smartschoolbharat.service.interfaces.TeacherClassService;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherClassServiceImpl implements TeacherClassService {

    private final TeacherClassRepository teacherClassRepository;
    private final TeacherRepository teacherRepository;
    private final SchoolRepository schoolRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;
    private final AcademicYearRepository academicYearRepository;

    // ================= ASSIGN TEACHER =================
    @Override
    public ApiResponse<TeacherClassResponse> assignTeacherToClass(
            TeacherClassAssignRequest request
    ) {

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("Teacher not found"));

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        SchoolClass schoolClass = schoolClassRepository
                .findById(request.getClassId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("Class not found"));

        Section section = sectionRepository
                .findById(request.getSectionId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("Section not found"));

        AcademicYear academicYear = academicYearRepository
                .findById(request.getAcademicYearId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("Academic year not found"));

        // 🔐 School validation
        if (!teacher.getSchool().getId().equals(request.getSchoolId())) {
            throw new IllegalStateException("Teacher does not belong to this school");
        }

        if (!schoolClass.getSchool().getId().equals(request.getSchoolId())) {
            throw new IllegalStateException("Class does not belong to this school");
        }

        if (!academicYear.getSchool().getId().equals(request.getSchoolId())) {
            throw new IllegalStateException("Academic year does not belong to this school");
        }

        // 🚫 Duplicate prevention
        boolean exists = teacherClassRepository
                .existsByTeacher_IdAndSchoolClass_IdAndSection_IdAndSubjectAndAcademicYear_IdAndIsDeletedFalse(
                        request.getTeacherId(),
                        request.getClassId(),
                        request.getSectionId(),
                        request.getSubject(),
                        request.getAcademicYearId()
                );

        if (exists) {
            throw new IllegalStateException(
                    "Teacher already assigned to this class/section/subject in this academic year"
            );
        }

        // 💾 SAVE ENTITY
        TeacherClass teacherClass = TeacherClass.builder()
                .teacher(teacher)
                .school(school)
                .schoolClass(schoolClass)
                .section(section)
                .academicYear(academicYear)
                .subject(request.getSubject())
                .active(true)
                .build();

        TeacherClass saved = teacherClassRepository.save(teacherClass);

        // 📦 RESPONSE DTO
        TeacherClassResponse response = TeacherClassResponse.builder()
                .id(saved.getId())
                .teacherId(teacher.getId())
                .classId(schoolClass.getId())
                .sectionId(section.getId())
                .subject(saved.getSubject())
                .academicYearId(academicYear.getId())
                .build();

        // 📤 FINAL API RESPONSE
        return ApiResponse.<TeacherClassResponse>builder()
                .message("Teacher assigned successfully")
                .status(true)
                .data(response)
                .build();
    }

    // ================= GET TEACHER CLASSES =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<TeacherClassResponse>> getTeacherClasses(
            Long teacherId,
            Long academicYearId
    ) {

        List<TeacherClass> list = teacherClassRepository
                .findByTeacher_IdAndAcademicYear_IdAndIsDeletedFalse(
                        teacherId,
                        academicYearId
                );

        List<TeacherClassResponse> response = list.stream()
                .map(tc -> TeacherClassResponse.builder()
                        .id(tc.getId())
                        .teacherId(tc.getTeacher().getId())
                        .classId(tc.getSchoolClass().getId())
                        .sectionId(tc.getSection().getId())
                        .subject(tc.getSubject())
                        .academicYearId(tc.getAcademicYear().getId())
                        .build()
                )
                .toList();

        return ApiResponse.<List<TeacherClassResponse>>builder()
                .status(true)
                .message("Teacher classes fetched successfully")
                .data(response)
                .build();
    }
    // ================= REMOVE / DEACTIVATE =================
    @Override
    public ApiResponse<Void> removeTeacherFromClass(Long teacherClassId) {

        TeacherClass teacherClass =
                teacherClassRepository
                        .findByIdAndIsDeletedFalse(teacherClassId)
                        .orElseThrow(() ->
                                new ResourseNotFoundException("Assignment not found"));

        teacherClass.setActive(false);
        teacherClass.setIsDeleted(true);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Assignment removed successfully")
                .build();
    }
}