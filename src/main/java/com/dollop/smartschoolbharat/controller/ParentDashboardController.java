package com.dollop.smartschoolbharat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.ParentDashboardResponse;
import com.dollop.smartschoolbharat.service.interfaces.ParentDashboardService;

@RestController
@RequestMapping("/api/parent/dashboard")
public class ParentDashboardController {

    @Autowired
    private ParentDashboardService parentDashboardService;

    @PreAuthorize("hasRole('PARENT')")
    @GetMapping
    public ResponseEntity<ApiResponse<ParentDashboardResponse>> getDashboard(
            @RequestHeader("Authorization") String token
    ) {

        // 🔥 remove Bearer
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        //  CALL NEW METHOD (full dashboard)
        ParentDashboardResponse response =
                parentDashboardService.getParentDashboard(token);

        return ResponseEntity.ok(
                ApiResponse.<ParentDashboardResponse>builder()
                        .status(true)
                        .message("Dashboard fetched successfully")
                        .data(response)
                        .build()
        );
    }
}