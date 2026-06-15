package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.request.*;
import com.dollop.smartschoolbharat.response.*;
import com.dollop.smartschoolbharat.security.CustomUserDetails;
import com.dollop.smartschoolbharat.service.interfaces.SchoolAdminService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/school-admins")
@RequiredArgsConstructor
public class SchoolAdminController {

    private final SchoolAdminService schoolAdminService;

   
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> registerSchoolAdmin(
            @Valid @RequestBody SchoolAdminRegistrationRequest request) {

        return ResponseEntity.ok(
                schoolAdminService.registerSchoolAdmin(request)
        );
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verifySchoolAdmin(
            @Valid @RequestBody StateAdminVerifyOtpRequest request) {

        return ResponseEntity.ok(
                schoolAdminService.verifySchoolAdmin(request)
        );
    }

   
    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @PostMapping("/assign")
    public ResponseEntity<ApiResponse<Long>> assignSchoolAdmin(
            @Valid @RequestBody SchoolAdminAssignRequest request,
            @AuthenticationPrincipal CustomUserDetails principal) {

        return ResponseEntity.ok(
                schoolAdminService.assignSchoolAdmin(
                        request.getUserId(),
                        request.getSchoolId(),
                        principal.getUserId()
                )
        );
    }

    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{schoolAdminId}")
    public ResponseEntity<ApiResponse<Void>> deactivateSchoolAdmin(
            @PathVariable Long schoolAdminId,
            @AuthenticationPrincipal CustomUserDetails principal) {

        return ResponseEntity.ok(
                schoolAdminService.deactivateSchoolAdmin(
                        schoolAdminId,
                        principal.getUserId()
                )
        );
    }

  
    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<ApiResponse<List<SchoolAdminResponse>>> getAdminsBySchool(
            @PathVariable Long schoolId,
            @AuthenticationPrincipal CustomUserDetails principal) {

        return ResponseEntity.ok(
                schoolAdminService.getAdminsBySchool(
                        schoolId,
                        principal.getUserId()
                )
        );
    }

   
    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> toggleStatus(
            @PathVariable Long id,
            @RequestParam boolean isActive) {

        return ResponseEntity.ok(
                schoolAdminService.toggleSchoolAdminStatus(id, isActive)
        );
    }

 

    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @GetMapping("/count")
    public ResponseEntity<Long> countSchoolAdmins() {
        return ResponseEntity.ok(
                schoolAdminService.countSchoolAdmins()
        );
    }
}