package com.dollop.smartschoolbharat.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.request.StateAdminRegistrationRequest;
import com.dollop.smartschoolbharat.request.StateAdminUpdateRequest;
import com.dollop.smartschoolbharat.request.StateAdminVerifyOtpRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.StateAdminResponse;
import com.dollop.smartschoolbharat.service.interfaces.StateAdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/state-admins")
@RequiredArgsConstructor
public class StateAdminController {

    private final StateAdminService stateAdminService;

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> registerStateAdmin(
            @Valid @RequestBody StateAdminRegistrationRequest request) {

        return ResponseEntity.ok(
                stateAdminService.registerStateAdmin(request)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verifyStateAdminOtp(
            @Valid @RequestBody StateAdminVerifyOtpRequest request) {

        return ResponseEntity.ok(
                stateAdminService.verifyStateAdminOtp(request)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponse<Void>> updateStateAdmin(
            @Valid @RequestBody StateAdminUpdateRequest request) {

        return ResponseEntity.ok(
                stateAdminService.updateStateAdmin(request)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<Page<StateAdminResponse>> getAllStateAdmins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                stateAdminService.getAllStateAdmins(page, size)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StateAdminResponse>> getStateAdminById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                stateAdminService.getStateAdminById(id)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStateAdmin(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                stateAdminService.deleteStateAdmin(id)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> toggleStateAdminStatus(
            @PathVariable Long id,
            @RequestParam boolean isActive) {

        return ResponseEntity.ok(
                stateAdminService.toggleStateAdminStatus(id, isActive)
        );
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/count")
    public ResponseEntity<Long> countStateAdmins() {

        return ResponseEntity.ok(
                stateAdminService.countStateAdmins()
        );
    }
}