package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.request.PlanRequestDTO;
import com.dollop.smartschoolbharat.response.PlanResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.PlanService;
@RestController
@RequestMapping("api/plan")
public class PlanController {
	  @Autowired
	    private PlanService planService;
	  @PreAuthorize("hasRole('SUPER_ADMIN')")
	    @PostMapping
	    public ResponseEntity<PlanResponseDTO> createPlan(@RequestBody PlanRequestDTO dto) {
	        return ResponseEntity.ok(planService.createPlan(dto));
	    }
	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
	    @GetMapping("/{id}")
	    public ResponseEntity<PlanResponseDTO> getById(@PathVariable Long id) {
	        return ResponseEntity.ok(planService.getPlanById(id));
	    }
	    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
	    @GetMapping
	    public ResponseEntity<List<PlanResponseDTO>> getAll() {
	        return ResponseEntity.ok(planService.getAllPlans());
	    }

	    
	    @PreAuthorize("hasRole('SUPER_ADMIN')")
	    @PutMapping("/{id}")
	    public ResponseEntity<PlanResponseDTO> update(@PathVariable Long id,
	                                                  @RequestBody PlanRequestDTO dto) {
	        return ResponseEntity.ok(planService.updatePlan(id, dto));
	    }
	    @PreAuthorize("hasRole('SUPER_ADMIN')")
	    @DeleteMapping("/{id}")
	    public ResponseEntity<String> delete(@PathVariable Long id) {
	        planService.deletePlan(id);
	        return ResponseEntity.ok("Plan deleted successfully");
	    }
}
