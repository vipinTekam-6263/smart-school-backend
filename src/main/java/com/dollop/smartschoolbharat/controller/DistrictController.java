package com.dollop.smartschoolbharat.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.request.DistrictRegistrationRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.DistrictResponse;
import com.dollop.smartschoolbharat.service.interfaces.DistrictService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/districts")
@RequiredArgsConstructor
public class DistrictController {

    private final DistrictService districtService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN','STATE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> addDistrict(
            @Valid @RequestBody DistrictRegistrationRequest request) {

        return ResponseEntity.ok(
                districtService.addDistrict(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','STATE_ADMIN')")
    public ResponseEntity<Page<DistrictResponse>> getAllDistricts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                districtService.getAllDistricts(page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','STATE_ADMIN')")
    public ResponseEntity<ApiResponse<DistrictResponse>> getDistrictById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                districtService.getDistrictById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateDistrict(
            @PathVariable Long id,
            @Valid @RequestBody DistrictRegistrationRequest request) {

        return ResponseEntity.ok(
                districtService.updateDistrict(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDistrict(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                districtService.deleteDistrict(id));
    }
}