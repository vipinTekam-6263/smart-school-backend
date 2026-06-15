package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.dollop.smartschoolbharat.entity.*;
import com.dollop.smartschoolbharat.enums.NoticeTarget;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.*;
import com.dollop.smartschoolbharat.request.NoticeRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.NoticeResponse;
import com.dollop.smartschoolbharat.service.interfaces.NoticeService;

@Service
@RequiredArgsConstructor
@Transactional
public class NoticeServiceImpl implements NoticeService {

    private final NoticeRepository noticeRepository;
    private final SchoolRepository schoolRepository;
    private final SchoolClassRepository classRepository;
    private final SectionRepository sectionRepository;

    // ================= CREATE =================
    @Override
    public ApiResponse<Long> createNotice(NoticeRequest request) {

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new ResourseNotFoundException("School not found"));

        SchoolClass schoolClass = null;
        if (request.getClassId() != null) {
            schoolClass = classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourseNotFoundException("Class not found"));
        }

        Section section = null;
        if (request.getSectionId() != null) {
            section = sectionRepository.findById(request.getSectionId())
                    .orElseThrow(() -> new ResourseNotFoundException("Section not found"));
        }

        // 🔥 Date validation
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalStateException("End date cannot be before start date");
        }
        Notice notice = Notice.builder()
                .school(school)
                .schoolClass(schoolClass)
                .section(section)
                .title(request.getTitle() != null ? request.getTitle().trim() : null)
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .noticeFor(request.getNoticeFor())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        Notice saved = noticeRepository.save(notice);

        return ApiResponse.<Long>builder()
                .status(true)
                .message("Notice created successfully")
                .data(saved.getId())
                .build();
    }

    // ================= UPDATE =================
    @Override
    public ApiResponse<Void> updateNotice(Long noticeId, NoticeRequest request) {

        Notice notice = noticeRepository.findByIdAndIsDeletedFalse(noticeId)
                .orElseThrow(() -> new ResourseNotFoundException("Notice not found"));

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalStateException("End date cannot be before start date");
        }

        SchoolClass schoolClass = null;
        if (request.getClassId() != null) {
            schoolClass = classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourseNotFoundException("Class not found"));
        }

        Section section = null;
        if (request.getSectionId() != null) {
            section = sectionRepository.findById(request.getSectionId())
                    .orElseThrow(() -> new ResourseNotFoundException("Section not found"));
        }

        notice.setTitle(request.getTitle().trim());
        notice.setDescription(request.getDescription().trim());
        notice.setNoticeFor(request.getNoticeFor());
        notice.setSchoolClass(schoolClass);
        notice.setSection(section);
        notice.setStartDate(request.getStartDate());
        notice.setEndDate(request.getEndDate());
        notice.setIsActive(request.getIsActive());

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Notice updated successfully")
                .build();
    }

    // ================= DEACTIVATE =================
    @Override
    public ApiResponse<Void> deactivateNotice(Long noticeId) {

        Notice notice = noticeRepository.findByIdAndIsDeletedFalse(noticeId)
                .orElseThrow(() -> new ResourseNotFoundException("Notice not found"));

        notice.setIsActive(false);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("Notice deactivated successfully")
                .build();
    }

    // ================= GET SCHOOL NOTICES =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<NoticeResponse>> getSchoolNotices(Long schoolId) {

        List<NoticeResponse> response = noticeRepository
                .findBySchool_IdAndIsDeletedFalse(schoolId)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<NoticeResponse>>builder()
                .status(true)
                .message("School notices fetched successfully")
                .data(response)
                .build();
    }

    // ================= PARENT NOTICES =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<NoticeResponse>> getParentVisibleNotices(
            Long schoolId,
            Long classId,
            Long sectionId
    ) {

        LocalDate today = LocalDate.now();

        List<NoticeResponse> response =
                noticeRepository
                        .findBySchool_IdAndNoticeForInAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIsDeletedFalse(
                                schoolId,
                                List.of(NoticeTarget.ALL, NoticeTarget.PARENT),
                                today,
                                today
                        )
                        .stream()
                        .filter(n ->
                                (n.getSchoolClass() == null || n.getSchoolClass().getId().equals(classId)) &&
                                (n.getSection() == null || n.getSection().getId().equals(sectionId))
                        )
                        .map(this::mapToResponse)
                        .toList();

        return ApiResponse.<List<NoticeResponse>>builder()
                .status(true)
                .message("Parent notices fetched")
                .data(response)
                .build();
    }

    // ================= TEACHER NOTICES =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<NoticeResponse>> getTeacherVisibleNotices(
            Long schoolId,
            Long classId,
            Long sectionId
    ) {

        LocalDate today = LocalDate.now();

        List<NoticeResponse> response =
                noticeRepository
                        .findBySchool_IdAndNoticeForInAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIsDeletedFalse(
                                schoolId,
                                List.of(NoticeTarget.ALL, NoticeTarget.TEACHER),
                                today,
                                today
                        )
                        .stream()
                        .filter(n ->
                                (n.getSchoolClass() == null || n.getSchoolClass().getId().equals(classId)) &&
                                (n.getSection() == null || n.getSection().getId().equals(sectionId))
                        )
                        .map(this::mapToResponse)
                        .toList();

        return ApiResponse.<List<NoticeResponse>>builder()
                .status(true)
                .message("Teacher notices fetched")
                .data(response)
                .build();
    }

    // ================= MAPPER =================
    private NoticeResponse mapToResponse(Notice notice) {

        return NoticeResponse.builder()
                .id(notice.getId())
                .schoolId(notice.getSchool().getId())
                .schoolName(notice.getSchool().getSchoolName())
                .classId(notice.getSchoolClass() != null ? notice.getSchoolClass().getId() : null)
                .className(notice.getSchoolClass() != null ? notice.getSchoolClass().getName() : null)
                .sectionId(notice.getSection() != null ? notice.getSection().getId() : null)
                .sectionName(notice.getSection() != null ? notice.getSection().getName() : null)
                .title(notice.getTitle())
                .description(notice.getDescription())
                .noticeFor(notice.getNoticeFor())
                .isActive(notice.getIsActive())
                .startDate(notice.getStartDate())
                .endDate(notice.getEndDate())
                .createdBy(notice.getCreatedBy())
                .updatedBy(notice.getUpdatedBy())
                .build();
    }
}