package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.request.BulkDeleteRequest;
import com.dollop.smartschoolbharat.request.StateRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.StateResponse;
import com.dollop.smartschoolbharat.service.interfaces.StateService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/states")
@RequiredArgsConstructor
public class StateController {

    private final StateService stateService;

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Void>> addState(
            @Valid @RequestBody StateRequest request) {

        return ResponseEntity.ok(stateService.addState(request));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<StateResponse>>> getAllStates() {
        return ResponseEntity.ok(stateService.getAllStates());
    }

    @GetMapping("/by-id")
    public ResponseEntity<ApiResponse<StateResponse>> getStateById(
            @RequestParam Long id) {

        return ResponseEntity.ok(stateService.getStateById(id));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PutMapping("/update")
    public ResponseEntity<ApiResponse<Void>> updateState(
            @RequestParam Long id,
            @Valid @RequestBody StateRequest request) {

        return ResponseEntity.ok(stateService.updateState(id, request));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<Void>> deleteState(
            @RequestParam Long id) {

        return ResponseEntity.ok(stateService.deleteState(id));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> getTotalStates() {
        return ResponseEntity.ok(stateService.getTotalStates());
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<StateResponse>>> searchStates(
            @RequestParam String query) {

        return ResponseEntity.ok(stateService.searchStates(query));
    }
    @PostMapping("/bulk-delete")
    public ResponseEntity<ApiResponse<Void>> bulkDelete(
            @RequestBody BulkDeleteRequest request) {

        return ResponseEntity.ok(stateService.bulkDeleteStates(request.getIds()));
    }
    @GetMapping("/exists")
    public ResponseEntity<ApiResponse<Boolean>> checkExists(
            @RequestParam String stateName) {

        return ResponseEntity.ok(stateService.checkStateExists(stateName));
    }
}