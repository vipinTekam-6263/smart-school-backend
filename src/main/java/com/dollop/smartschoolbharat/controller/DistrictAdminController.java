package com.dollop.smartschoolbharat.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.request.*;
import com.dollop.smartschoolbharat.response.*;
import com.dollop.smartschoolbharat.service.interfaces.DistrictAdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/district-admins")
@RequiredArgsConstructor
public class DistrictAdminController {

    private final DistrictAdminService districtAdminService;

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','STATE_ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> registerDistrictAdmin(
            @Valid @RequestBody DistrictAdminRequest request) {

        return ResponseEntity.ok(
                districtAdminService.registerDistrictAdmin(request)
        );
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','STATE_ADMIN')")
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verifyDistrictAdmin(
            @Valid @RequestBody DistrictAdminVerifyOtpRequest request) {

        return ResponseEntity.ok(
                districtAdminService.verifyDistrictAdmin(request)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponse<Void>> updateDistrictAdmin(
            @Valid @RequestBody DistrictAdminUpdateRequest request) {

        return ResponseEntity.ok(
                districtAdminService.updateDistrictAdmin(request)
        );
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','STATE_ADMIN')")
    @GetMapping
    public ResponseEntity<Page<DistrictAdminResponse>> getAllDistrictAdmins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                districtAdminService.getAllDistrictAdmins(page, size)
        );
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','STATE_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DistrictAdminResponse>> getDistrictAdminById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                districtAdminService.getDistrictAdminById(id)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDistrictAdmin(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                districtAdminService.deleteDistrictAdmin(id)
        );
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','STATE_ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<Page<DistrictAdminResponse>> searchDistrictAdmin(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long districtId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                districtAdminService.searchDistrictAdmins(name, districtId, page, size)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> toggleDistrictAdminStatus(
            @PathVariable Long id,
            @RequestParam boolean isActive) {

        return ResponseEntity.ok(
                districtAdminService.toggleDistrictAdminStatus(id, isActive)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/count")
    public ResponseEntity<Long> countDistrictAdmins() {
        return ResponseEntity.ok(
                districtAdminService.countDistrictAdmins()
        );
    }
}