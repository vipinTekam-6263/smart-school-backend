package com.dollop.smartschoolbharat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.response.AdminDashboardDto;
import com.dollop.smartschoolbharat.service.interfaces.SchoolAdminDashboardService;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private SchoolAdminDashboardService dashboardService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN')")
    public ResponseEntity<AdminDashboardDto> getDashboard() {

        AdminDashboardDto response =
                dashboardService.getDashboardCounts();

        return ResponseEntity.ok(response);
    }
}