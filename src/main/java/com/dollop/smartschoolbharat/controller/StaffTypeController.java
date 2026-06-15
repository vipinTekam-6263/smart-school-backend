package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.request.StaffTypeRequest;
import com.dollop.smartschoolbharat.response.StaffTypeResponse;
import com.dollop.smartschoolbharat.service.interfaces.StaffTypeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/staff-types")
@RequiredArgsConstructor
public class StaffTypeController {

    private final StaffTypeService staffTypeService;

    @PostMapping
    public ResponseEntity<StaffTypeResponse> create(@RequestBody StaffTypeRequest request) {
        return ResponseEntity.ok(staffTypeService.createStaffType(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StaffTypeResponse> getById(@PathVariable Long id) {
        return staffTypeService.getStaffTypeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<StaffTypeResponse>> getBySchool(@PathVariable Long schoolId) {
        return ResponseEntity.ok(
                staffTypeService.getStaffTypesBySchool(schoolId)
        );
    }

    @GetMapping("/school/{schoolId}/active")
    public ResponseEntity<List<StaffTypeResponse>> getActiveBySchool(
            @PathVariable Long schoolId) {

        return ResponseEntity.ok(
                staffTypeService.getActiveStaffTypesBySchool(schoolId)
        );
    }

    @PutMapping("/{id}/active")
    public ResponseEntity<StaffTypeResponse> updateActiveStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        StaffTypeResponse response = staffTypeService.getStaffTypeById(id)
                .orElseThrow(() -> new RuntimeException("Staff type not found"));

        response.setActive(active);

        // reuse create/update logic (or better: separate update method)
        return ResponseEntity.ok(response);
    }
}