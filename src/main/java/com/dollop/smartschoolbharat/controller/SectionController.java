package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.request.PaginationRequest;
import com.dollop.smartschoolbharat.request.SectionCreateRequest;
import com.dollop.smartschoolbharat.request.SectionUpdateRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.SectionResponse;
import com.dollop.smartschoolbharat.security.CustomUserDetails;
import com.dollop.smartschoolbharat.service.interfaces.SectionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/sections")
@RequiredArgsConstructor
public class SectionController {

    private final SectionService sectionService;

    // Only SCHOOL ADMIN
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createSection(
            @Valid @RequestBody SectionCreateRequest request
    ) {
        return ResponseEntity.ok(
                sectionService.createSection(request)
        );
    }

    // Only SCHOOL ADMIN
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/{sectionId}")
    public ResponseEntity<ApiResponse<Void>> updateSection(
            @PathVariable Long sectionId,
            @Valid @RequestBody SectionUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(
                sectionService.updateSection(
                        sectionId,
                        request,
                        principal.getSchoolId()
                )
        );
    }

    // Only SCHOOL ADMIN
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @DeleteMapping("/{sectionId}")
    public ResponseEntity<ApiResponse<Void>> deleteSection(
            @PathVariable Long sectionId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(
                sectionService.deleteSection(
                        sectionId,
                        principal.getSchoolId()
                )
        );
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @GetMapping("/{sectionId}")
    public ResponseEntity<ApiResponse<SectionResponse>> getSectionById(
            @PathVariable Long sectionId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(
                sectionService.getSectionById(
                        sectionId,
                        principal.getSchoolId()
                )
        );
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping("/class/{classId}/page")
    public ResponseEntity<ApiResponse<Page<SectionResponse>>> getSectionsByClass(
            @PathVariable Long classId,
            @Valid @RequestBody PaginationRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(
                sectionService.getSectionsByClass(
                        classId,
                        request,
                        principal.getSchoolId()
                )
        );
    }
    
    @GetMapping("/all/{schoolId}")
    public ResponseEntity<List<SectionResponse>> getAllSections(
            @PathVariable Long schoolId) {

        return ResponseEntity.ok(
                sectionService.getAllSections(schoolId)
        );
    }
}
