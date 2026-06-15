package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.entity.Marks;
import com.dollop.smartschoolbharat.request.ParentRegistrationRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.NoticeResponse;
import com.dollop.smartschoolbharat.response.ParentDashboardResponse;
import com.dollop.smartschoolbharat.response.ParentResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.MarksService;
import com.dollop.smartschoolbharat.service.interfaces.NoticeService;
import com.dollop.smartschoolbharat.service.interfaces.ParentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/parent")
@RequiredArgsConstructor
@Slf4j
public class ParentController {

    private final MarksService marksService;
    private final NoticeService noticeService;
    private final ParentService parentService;

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Long>> createParent(
            @RequestBody ParentRegistrationRequest request
    ) {

        return ResponseEntity.ok(
                parentService.createParent(request)
        );
    }

    // 🔥 NEW: Get Parent by ID
    @PreAuthorize("hasRole('PARENT')")
    @GetMapping("/{parentId}")
    public ResponseEntity<ApiResponse<ParentResponseDTO>> getParentById(
            @PathVariable Long parentId) {
        log.info("Fetching parent by ID: {}", parentId);
        return ResponseEntity.ok(
                parentService.getParentById(parentId)
        );
    }

    // Get Parent by User ID  
    @PreAuthorize("hasRole('PARENT')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<ParentResponseDTO>> getParentByUserId(
            @PathVariable Long userId) {
        log.info("Fetching parent by userId: {}", userId);
        return ResponseEntity.ok(
                parentService.getParentByUserId(userId)
        );
    }

    @PreAuthorize("hasRole('PARENT')")
    @GetMapping("/results")
    public ResponseEntity<ApiResponse<List<Marks>>> getResults(
            @RequestParam Long studentId,
            @RequestParam Long academicYearId) {
        log.info("Parent fetching results for student: {}, year: {}", studentId, academicYearId);
        return ResponseEntity.ok(
                marksService.getParentPublishedResults(studentId, academicYearId)
        );
    }
    
    @PreAuthorize("hasRole('PARENT')")
    @GetMapping("/notices")
    public ResponseEntity<ApiResponse<List<NoticeResponse>>> getParentNotices(
            @RequestParam Long schoolId,
            @RequestParam Long classId,
            @RequestParam Long sectionId) {
        log.info("Parent fetching notices - school: {}, class: {}, section: {}", 
                schoolId, classId, sectionId);
        return ResponseEntity.ok(
                noticeService.getParentVisibleNotices(schoolId, classId, sectionId)
        );
    }
   
//    @PreAuthorize("hasRole('PARENT')")
//    @GetMapping("/dashboard")
//    public ResponseEntity<ApiResponse<ParentDashboardResponse>> getDashboard(
//            @RequestParam Long studentId,
//            @RequestParam Long academicYearId) {
//        log.info("Parent dashboard - student: {}, year: {}", studentId, academicYearId);
//        return ResponseEntity.ok(
//                parentService.getParentDashboard(studentId, academicYearId)
//        );
//    }
}