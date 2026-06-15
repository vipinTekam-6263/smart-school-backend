package com.dollop.smartschoolbharat.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.*;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.*;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.service.interfaces.StudentClassService;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentClassServiceImpl implements StudentClassService {

    private final StudentClassRepository studentClassRepository;
    private final StudentRepository studentRepository;
    private final SchoolRepository schoolRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;
    private final AcademicYearRepository academicYearRepository;

    @Override
    public ApiResponse<Long> assignStudentToClass(
            Long studentId,
            Long schoolId,
            Long classId,
            Long sectionId,
            Long academicYearId
    ) {

        // 1️⃣ Student verify (school + soft delete safe)
        Student student = studentRepository
                .findByIdAndSchool_IdAndIsDeletedFalse(
                        studentId,
                        schoolId
                )
                .orElseThrow(() ->
                        new ResourseNotFoundException("Student not found"));

        // 2️⃣ School verify
        School school = schoolRepository
                .findById(schoolId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        // 3️⃣ Class verify
        SchoolClass schoolClass = schoolClassRepository
                .findById(classId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Class not found"));

        if (!schoolClass.getSchool().getId().equals(schoolId)) {
            throw new IllegalStateException(
                    "Class does not belong to this school");
        }

        // 4️⃣ Section verify
        Section section = sectionRepository
                .findById(sectionId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Section not found"));

        if (!section.getSchoolClass().getId().equals(classId)) {
            throw new IllegalStateException(
                    "Section does not belong to this class");
        }

        // 5️⃣ Academic Year verify
        AcademicYear academicYear = academicYearRepository
                .findById(academicYearId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Academic year not found"));

        if (!academicYear.getSchool().getId().equals(schoolId)) {
            throw new IllegalStateException(
                    "Academic year does not belong to this school");
        }

        // 6️⃣ Prevent duplicate assignment same academic year
        if (studentClassRepository
                .existsByStudent_IdAndAcademicYear_Id(
                        studentId,
                        academicYearId)) {

            throw new IllegalStateException(
                    "Student already assigned in this academic year");
        }

        // 7️⃣ Deactivate previous current record
        studentClassRepository
                .findByStudent_IdAndIsCurrentTrue(studentId)
                .ifPresent(existing -> existing.setIsCurrent(false));

        // 8️⃣ Auto roll number (section + academic year)
        Integer maxRollNo = studentClassRepository
                .findMaxRollNo(sectionId, academicYearId);

        Integer newRollNo =
                (maxRollNo == null ? 1 : maxRollNo + 1);

        // 9️⃣ Build entity
        StudentClass studentClass = StudentClass.builder()
                .student(student)
                .school(school)
                .schoolClass(schoolClass)
                .section(section)
                .academicYear(academicYear)
                .rollNo(String.valueOf(newRollNo))
                .isCurrent(true)
                .build();

        StudentClass saved =
                studentClassRepository.save(studentClass);

        return ApiResponse.<Long>builder()
                .status(true)
                .message("Student assigned to class successfully")
                .data(saved.getId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentClass> getCurrentClassOfStudent(Long studentId) {

        StudentClass studentClass =
                studentClassRepository
                        .findByStudent_IdAndIsCurrentTrue(studentId)
                        .orElseThrow(() ->
                                new ResourseNotFoundException(
                                        "Current class not found"));

        return ApiResponse.<StudentClass>builder()
                .status(true)
                .message("Current class fetched successfully")
                .data(studentClass)
                .build();
    }
}