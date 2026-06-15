package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.enums.StaffStatus;
import com.dollop.smartschoolbharat.request.StaffRequest;
import com.dollop.smartschoolbharat.response.StaffResponse;
import com.dollop.smartschoolbharat.service.interfaces.StaffService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<StaffResponse> createStaff(@RequestBody StaffRequest request) {
        return ResponseEntity.ok(staffService.createStaff(request));
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<StaffResponse> getStaffById(@PathVariable Long id) {
        return ResponseEntity.ok(staffService.getStaffById(id));
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<StaffResponse> getStaffByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(staffService.getStaffByUserId(userId));
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<StaffResponse>> getStaffBySchool(
            @PathVariable Long schoolId) {
        return ResponseEntity.ok(staffService.getStaffBySchool(schoolId));
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @GetMapping("/type/{staffTypeId}")
    public ResponseEntity<List<StaffResponse>> getStaffByStaffType(
            @PathVariable Long staffTypeId) {
        return ResponseEntity.ok(
                staffService.getStaffByStaffType(staffTypeId));
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<StaffResponse> updateStaffStatus(
            @PathVariable Long id,
            @RequestParam StaffStatus status) {

        return ResponseEntity.ok(
                staffService.updateStaffStatus(id, status));
    }
}