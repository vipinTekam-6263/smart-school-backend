package com.dollop.smartschoolbharat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.service.interfaces.DashboardService;

import jakarta.servlet.http.HttpServletRequest;
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
	 @Autowired
	    private DashboardService dashboardService;

	    @Autowired
	    private HttpServletRequest request;

	    @PostMapping("/counts")
	    public ResponseEntity<?> getCounts() {

	        // ✅ Token extract from header
	        String header = request.getHeader("Authorization");
	        String token = header.substring(7);

	        return ResponseEntity.ok(dashboardService.getDashboardCounts(token));
	    }
	
}
