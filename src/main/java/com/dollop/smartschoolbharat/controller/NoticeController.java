package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.dollop.smartschoolbharat.request.NoticeRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.NoticeResponse;
import com.dollop.smartschoolbharat.service.interfaces.NoticeService;

@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createNotice(
            @Valid @RequestBody NoticeRequest request) {

        return ResponseEntity.ok(
                noticeService.createNotice(request)
        );
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<Void>> updateNotice(
            @PathVariable Long noticeId,
            @Valid @RequestBody NoticeRequest request) {

        return ResponseEntity.ok(
                noticeService.updateNotice(noticeId, request)
        );
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/deactivate/{noticeId}")
    public ResponseEntity<ApiResponse<Void>> deactivateNotice(
            @PathVariable Long noticeId) {

        return ResponseEntity.ok(
                noticeService.deactivateNotice(noticeId)
        );
    }

    // ================= GET SCHOOL NOTICES =================
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<ApiResponse<List<NoticeResponse>>> getSchoolNotices(
            @PathVariable Long schoolId) {

        return ResponseEntity.ok(
                noticeService.getSchoolNotices(schoolId)
        );
    }

    @PreAuthorize("hasRole('PARENT')")
    @GetMapping("/parent")
    public ResponseEntity<ApiResponse<List<NoticeResponse>>> getParentNotices(
            @RequestParam Long schoolId,
            @RequestParam Long classId,
            @RequestParam Long sectionId) {

        return ResponseEntity.ok(
                noticeService.getParentVisibleNotices(schoolId, classId, sectionId)
        );
    }

    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/teacher")
    public ResponseEntity<ApiResponse<List<NoticeResponse>>> getTeacherNotices(
            @RequestParam Long schoolId,
            @RequestParam Long classId,
            @RequestParam Long sectionId) {

        return ResponseEntity.ok(
                noticeService.getTeacherVisibleNotices(schoolId, classId, sectionId)
        );
    }
}