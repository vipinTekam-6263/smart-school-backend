package com.dollop.smartschoolbharat.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.dollop.smartschoolbharat.entity.*;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.*;
import com.dollop.smartschoolbharat.request.ExamScheduleRequest;
import com.dollop.smartschoolbharat.response.AcademicYearResponseDTO;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.ExamScheduleResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.ExamScheduleService;

@Service
@RequiredArgsConstructor
@Transactional
public class ExamScheduleServiceImpl implements ExamScheduleService {

    private final ExamScheduleRepository examScheduleRepository;
    private final SchoolRepository schoolRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;
    private final AcademicYearRepository academicYearRepository;

    // ================= CREATE =================
    @Override
    public ApiResponse<Long> createExamSchedule(
            ExamScheduleRequest request
    ) {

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

        // 🔐 Duplicate prevention
        if (examScheduleRepository
                .existsBySchool_IdAndSchoolClass_IdAndSection_IdAndSubjectAndExamDateAndAcademicYear_IdAndIsDeletedFalse(
                        request.getSchoolId(),
                        request.getClassId(),
                        request.getSectionId(),
                        request.getSubject(),
                        request.getExamDate(),
                        request.getAcademicYearId()
                )) {

            throw new IllegalStateException(
                    "Exam already scheduled for this subject on this date");
        }

        // ⏰ Time validation
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new IllegalStateException(
                    "End time cannot be before start time");
        }

        // 🎯 Marks validation
        if (request.getPassingMarks() != null &&
                request.getPassingMarks() > request.getMaxMarks()) {

            throw new IllegalStateException(
                    "Passing marks cannot exceed max marks");
        }

        ExamSchedule examSchedule = ExamSchedule.builder()
                .school(school)
                .schoolClass(schoolClass)
                .section(section)
                .academicYear(academicYear)
                .examType(request.getExamType())
                .subject(request.getSubject())
                .examDate(request.getExamDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .maxMarks(request.getMaxMarks())
                .passingMarks(request.getPassingMarks())
                .marksEntryEnabled(false)
                .resultPublished(false)
                .isActive(true)
                
                .build();

        ExamSchedule saved = examScheduleRepository.save(examSchedule);

        return ApiResponse.<Long>builder()
                .status(true)
                .message("Exam scheduled successfully")
                .data(saved.getId())
                .build();
    }

    // ================= UPDATE =================
    @Override
    public ApiResponse<Void> updateExamSchedule(
            Long id,
            ExamScheduleRequest request
    ) {

        ExamSchedule exam = examScheduleRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Exam not found"));

        exam.setExamDate(request.getExamDate());
        exam.setStartTime(request.getStartTime());
        exam.setEndTime(request.getEndTime());
        exam.setMaxMarks(request.getMaxMarks());
        exam.setPassingMarks(request.getPassingMarks());

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Exam updated successfully")
                .build();
    }

    // ================= FETCH =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<ExamScheduleResponseDTO>> getSchoolExams(
            Long schoolId,
            Long academicYearId
    ) {

        List<ExamSchedule> list =
                examScheduleRepository
                        .findBySchool_IdAndAcademicYear_IdAndIsDeletedFalse(
                                schoolId,
                                academicYearId
                        );

        List<ExamScheduleResponseDTO> responseList =
                list.stream()
                        .map(exam -> {
                            ExamScheduleResponseDTO dto = ExamScheduleResponseDTO.builder()
                                    .id(exam.getId())
                                    .schoolId(exam.getSchool().getId())
                                    .schoolName(exam.getSchool().getSchoolName())
                                    .classId(exam.getSchoolClass().getId())
                                    .className(exam.getSchoolClass().getName())
                                    .sectionId(exam.getSection().getId())
                                    .sectionName(exam.getSection().getName())
                                    .academicYearId(exam.getAcademicYear().getId())
                                    .academicYearName(exam.getAcademicYear().getYear())
                                    .examType(exam.getExamType())
                                    .subject(exam.getSubject())
                                    .examDate(exam.getExamDate())
                                    .startTime(exam.getStartTime())
                                    .endTime(exam.getEndTime())
                                    .maxMarks(exam.getMaxMarks())
                                    .passingMarks(exam.getPassingMarks())
                                    .isActive(exam.getIsActive())
                                    .marksEntryEnabled(exam.getMarksEntryEnabled())
                                    .resultPublished(exam.getResultPublished())
                                    .createdBy(exam.getCreatedBy())
                                    .updatedBy(exam.getUpdatedBy())
                                    .build();

                            return dto;
                        })
                        .collect(Collectors.toList());
        return ApiResponse.<List<ExamScheduleResponseDTO>>builder()
                .status(true)
                .message("Exams fetched successfully")
                .data(responseList)
                .build();
    }
    // ================= DELETE =================
    @Override
    public ApiResponse<Void> deleteExamSchedule(Long id) {

        ExamSchedule exam = examScheduleRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourseNotFoundException("Exam not found"));

        exam.setIsDeleted(true);
        exam.setIsActive(false);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Exam deleted successfully")
                .build();
    }

	@Override
	public ApiResponse<List<AcademicYearResponseDTO>> getAllAcademicYears(Long schoolId) {
		 List<AcademicYear> list = academicYearRepository
		            .findBySchool_IdAndActiveTrue(schoolId);

		    List<AcademicYearResponseDTO> response = list.stream()
		            .map(a -> AcademicYearResponseDTO.builder()
		                    .id(a.getId())
		                    .year(a.getYear())
		                    .build())
		            .toList();

		    return ApiResponse.<List<AcademicYearResponseDTO>>builder()
		            .status(true)
		            .message("Academic years fetched")
		            .data(response)
		            .build();
	}
}