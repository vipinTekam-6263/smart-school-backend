package com.dollop.smartschoolbharat.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.dollop.smartschoolbharat.entity.*;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.*;
import com.dollop.smartschoolbharat.request.MarksEntryRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.service.interfaces.MarksService;

@Service
@RequiredArgsConstructor
@Transactional
public class MarksServiceImpl implements MarksService {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final SchoolRepository schoolRepository;
    private final AcademicYearRepository academicYearRepository;

    // ================= ENTER MARKS =================
    @Override
    public ApiResponse<Long> enterMarks(MarksEntryRequest request) {

        Student student = studentRepository
                .findByIdAndSchool_IdAndIsDeletedFalse(
                        request.getStudentId(),
                        request.getSchoolId()
                )
                .orElseThrow(() ->
                        new ResourseNotFoundException("Student not found"));

        ExamSchedule examSchedule = examScheduleRepository
                .findById(request.getExamScheduleId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("Exam schedule not found"));

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("School not found"));

        AcademicYear academicYear = academicYearRepository
                .findById(request.getAcademicYearId())
                .orElseThrow(() ->
                        new ResourseNotFoundException("Academic year not found"));

        // 🔐 School validation
        if (!examSchedule.getSchool().getId().equals(request.getSchoolId())) {
            throw new IllegalStateException("Exam does not belong to this school");
        }

        // 🔒 Marks entry enabled check
        if (!examSchedule.getMarksEntryEnabled()) {
            throw new IllegalStateException("Marks entry is not enabled for this exam");
        }

        // 🚫 Duplicate prevention
        if (marksRepository
                .existsByStudent_IdAndExamSchedule_IdAndIsDeletedFalse(
                        request.getStudentId(),
                        request.getExamScheduleId())) {

            throw new IllegalStateException(
                    "Marks already entered for this student");
        }

        // 📌 Validation: absent logic
        if (!request.getIsAbsent() &&
                request.getMarksObtained() == null) {

            throw new IllegalStateException(
                    "Marks required if student is not absent");
        }

        // 📌 Max marks validation
        if (!request.getIsAbsent() &&
                request.getMarksObtained() > examSchedule.getMaxMarks()) {

            throw new IllegalStateException(
                    "Marks cannot exceed max marks");
        }

        Marks marks = Marks.builder()
                .student(student)
                .examSchedule(examSchedule)
                .school(school)
                .academicYear(academicYear)
                .marksObtained(
                        request.getIsAbsent() ? null : request.getMarksObtained()
                )
                .isAbsent(request.getIsAbsent())
                .remarks(request.getRemarks())
                .build();

        Marks saved = marksRepository.save(marks);

        return ApiResponse.<Long>builder()
                .status(true)
                .message("Marks entered successfully")
                .data(saved.getId())
                .build();
    }

    // ================= UPDATE MARKS =================
    @Override
    public ApiResponse<Void> updateMarks(
            Long marksId,
            MarksEntryRequest request
    ) {

        Marks marks = marksRepository
                .findByIdAndIsDeletedFalse(marksId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Marks not found"));

        ExamSchedule examSchedule = marks.getExamSchedule();

        // 🔒 Do not allow update after result published
        if (examSchedule.getResultPublished()) {
            throw new IllegalStateException("Cannot update marks after result is published");
        }

        // 🔒 Marks entry enabled check
        if (!examSchedule.getMarksEntryEnabled()) {
            throw new IllegalStateException("Marks entry is not enabled for this exam");
        }

        if (!request.getIsAbsent() &&
                request.getMarksObtained() == null) {

            throw new IllegalStateException(
                    "Marks required if student is not absent");
        }

        if (!request.getIsAbsent() &&
                request.getMarksObtained() > examSchedule.getMaxMarks()) {

            throw new IllegalStateException(
                    "Marks cannot exceed max marks");
        }

        marks.setIsAbsent(request.getIsAbsent());
        marks.setMarksObtained(
                request.getIsAbsent() ? null : request.getMarksObtained()
        );
        marks.setRemarks(request.getRemarks());

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Marks updated successfully")
                .build();
    }

    // ================= SOFT DELETE =================
    @Override
    public ApiResponse<Void> deleteMarks(Long marksId) {

        Marks marks = marksRepository
                .findByIdAndIsDeletedFalse(marksId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Marks not found"));

        marks.setIsDeleted(true);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Marks deleted successfully")
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<Marks>> getStudentMarks(
            Long studentId,
            Long academicYearId
    ) {

        List<Marks> list =
                marksRepository
                        .findByStudent_IdAndAcademicYear_IdAndIsDeletedFalse(
                                studentId,
                                academicYearId);

        return ApiResponse.<List<Marks>>builder()
                .status(true)
                .message("Marks fetched successfully")
                .data(list)
                .build();
    }
    
    @Override
    public ApiResponse<Void> publishResult(Long examScheduleId, Long schoolId) {

        ExamSchedule examSchedule = examScheduleRepository
                .findByIdAndIsDeletedFalse(examScheduleId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Exam schedule not found"));

        // 🔐 School validation
        if (!examSchedule.getSchool().getId().equals(schoolId)) {
            throw new IllegalStateException("Exam does not belong to this school");
        }

        // 🚫 Already published check
        if (examSchedule.getResultPublished()) {
            throw new IllegalStateException("Result already published");
        }

        // 📌 Check marks exist
        List<Marks> marksList =
                marksRepository.findByExamSchedule_IdAndIsDeletedFalse(
                        examScheduleId);

        if (marksList.isEmpty()) {
            throw new IllegalStateException("Cannot publish result. No marks entered.");
        }

        // 🔒 Lock exam
        examSchedule.setResultPublished(true);
        examSchedule.setMarksEntryEnabled(false);

        examScheduleRepository.save(examSchedule);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Result published successfully")
                .build();
    }
    
    @Override
    public ApiResponse<Void> enableMarksEntry(Long examScheduleId, Long schoolId) {

        ExamSchedule examSchedule = examScheduleRepository
                .findByIdAndIsDeletedFalse(examScheduleId)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Exam schedule not found"));

        // 🔐 School validation
        if (!examSchedule.getSchool().getId().equals(schoolId)) {
            throw new IllegalStateException("Exam does not belong to this school");
        }

        // 🚫 If already published, do not allow enabling again
        if (examSchedule.getResultPublished()) {
            throw new IllegalStateException("Result already published. Cannot enable marks entry.");
        }

        // 🚫 If already enabled
        if (examSchedule.getMarksEntryEnabled()) {
            throw new IllegalStateException("Marks entry already enabled");
        }

        examSchedule.setMarksEntryEnabled(true);
        examScheduleRepository.save(examSchedule);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Marks entry enabled successfully")
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<Marks>> getParentPublishedResults(
            Long studentId,
            Long academicYearId
    ) {

        List<Marks> list =
                marksRepository
                        .findByStudent_IdAndAcademicYear_IdAndExamSchedule_ResultPublishedTrueAndIsDeletedFalse(
                                studentId,
                                academicYearId
                        );

        return ApiResponse.<List<Marks>>builder()
                .status(true)
                .message("Published results fetched successfully")
                .data(list)
                .build();
    }
}