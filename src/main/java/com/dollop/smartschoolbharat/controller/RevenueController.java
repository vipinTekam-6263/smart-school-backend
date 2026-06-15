package com.dollop.smartschoolbharat.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.service.interfaces.RevenueService;

@RestController
@RequestMapping("/api/revenue")
public class RevenueController {
	 @Autowired
	    private RevenueService revenueService;

	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
	    @GetMapping("/total")
	    public ResponseEntity<Double> getTotalRevenue() {
	        return ResponseEntity.ok(revenueService.getTotalRevenue());
	    }

	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
	    @GetMapping("/district/{districtId}")
	    public ResponseEntity<Double> getByDistrict(@PathVariable Long districtId) {
	        return ResponseEntity.ok(revenueService.getRevenueByDistrict(districtId));
	    }

	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
	    @GetMapping("/plan/{planId}")
	    public ResponseEntity<Double> getByPlan(@PathVariable Long planId) {
	        return ResponseEntity.ok(revenueService.getRevenueByPlan(planId));
	    }
	    @PreAuthorize("hasRole('SUPER_ADMIN')")
	    @GetMapping("/filter")
	    public ResponseEntity<Double> getFilteredRevenue(
	    		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
	    		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
	    	System.out.println("FILTER API HIT");
	        Double revenue = revenueService.getRevenueByDateRange(fromDate, toDate);

	        return ResponseEntity.ok(revenue);
	    }
}
