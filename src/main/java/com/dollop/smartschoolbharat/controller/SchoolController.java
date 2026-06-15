package com.dollop.smartschoolbharat.controller;

import java.util.Map;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.request.PaginationRequest;
import com.dollop.smartschoolbharat.request.SchoolCreateRequest;
import com.dollop.smartschoolbharat.request.SchoolUpdateRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.SchoolResponse;
import com.dollop.smartschoolbharat.security.CustomUserDetails;
import com.dollop.smartschoolbharat.service.interfaces.SchoolService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/api/schools")
@RequiredArgsConstructor
public class SchoolController {

    private final SchoolService schoolService;

    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createSchool(
            @Valid @RequestBody SchoolCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(
                schoolService.createSchool(
                        request,
                        principal.getUserId()
                )
        );
    }

    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @PutMapping("/{schoolId}")
    public ResponseEntity<ApiResponse<Void>> updateSchool(
            @PathVariable Long schoolId,
            @RequestBody SchoolUpdateRequest request
    ) {
        return ResponseEntity.ok(
                schoolService.updateSchool(
                        schoolId,
                        request
                )
        );
    }

    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{schoolId}")
    public ResponseEntity<ApiResponse<Void>> deleteSchool(
            @PathVariable Long schoolId
    ) {
        return ResponseEntity.ok(
                schoolService.deleteSchool(schoolId)
        );
    }

    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @GetMapping("/{schoolId}")
    public ResponseEntity<ApiResponse<SchoolResponse>> getSchoolById(
            @PathVariable Long schoolId
    ) {
        return ResponseEntity.ok(
                schoolService.getSchoolById(schoolId)
        );
    }

    @PreAuthorize("hasAnyRole('DISTRICT_ADMIN','SUPER_ADMIN')")
    @PostMapping("/district/{districtId}/page")
    public ResponseEntity<ApiResponse<Page<SchoolResponse>>> getSchoolsByDistrict(
            @PathVariable Long districtId,
            @Valid @RequestBody PaginationRequest request
    ) {
        return ResponseEntity.ok(
                schoolService.getSchoolsByDistrict(
                        districtId,
                        request
                )
        );
    }
    
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<SchoolResponse>>> getAllSchools(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<SchoolResponse> schools = schoolService.getAllSchools(page, size);

        return ResponseEntity.ok(
        		ApiResponse.<Page<SchoolResponse>>builder()
    	        .status(true)
        	        .message("All Schools")
        	        .data(schools)
        	        .build()
        	);
    }
    
    @GetMapping("/stats/schools")
    public ResponseEntity<?> getSchoolStats() {

        long activeSchools = schoolService.getActiveSchoolsCount();

        return ResponseEntity.ok(
            Map.of("activeSchools", activeSchools)
        );
    }
}