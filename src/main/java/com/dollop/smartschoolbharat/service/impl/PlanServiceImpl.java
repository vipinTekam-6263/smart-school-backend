package com.dollop.smartschoolbharat.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.Plan;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.PlanRepository;
import com.dollop.smartschoolbharat.request.PlanRequestDTO;
import com.dollop.smartschoolbharat.response.PlanResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.PlanService;
@Service
public class PlanServiceImpl  implements PlanService {
	 @Autowired
	    private PlanRepository planRepository;

	    @Override
	    public PlanResponseDTO createPlan(PlanRequestDTO requestDTO) {

	        // 🔥 Duplicate check (optional but good)
	        boolean exists = planRepository.findAll().stream()
	                .anyMatch(p -> p.getPlanName().equalsIgnoreCase(requestDTO.getPlanName()));

	        if (exists) {
	            throw new ResourseAlreadyExistsException("Plan already exists with name: " + requestDTO.getPlanName());
	        }

	        Plan plan = new Plan();
	        plan.setPlanName(requestDTO.getPlanName());
	        plan.setPrice(requestDTO.getPrice());
	        plan.setStudentLimit(requestDTO.getStudentLimit());
	        plan.setDescription(requestDTO.getDescription());
	        plan.setIsActive(requestDTO.getIsActive() != null ? requestDTO.getIsActive() : true);

	        Plan saved = planRepository.save(plan);

	        return mapToResponse(saved);
	    }

	    @Override
	    public PlanResponseDTO getPlanById(Long planId) {

	        Plan plan = planRepository.findById(planId)
	                .orElseThrow(() -> new ResourseNotFoundException("Plan not found with id: " + planId));

	        return mapToResponse(plan);
	    }

	    @Override
	    public List<PlanResponseDTO> getAllPlans() {

	        return planRepository.findAll()
	                .stream()
	                .map(this::mapToResponse)
	                .collect(Collectors.toList());
	    }

	    @Override
	    public PlanResponseDTO updatePlan(Long planId, PlanRequestDTO requestDTO) {

	        Plan plan = planRepository.findById(planId)
	                .orElseThrow(() -> new ResourseNotFoundException("Plan not found with id: " + planId));

	        plan.setPlanName(requestDTO.getPlanName());
	        plan.setPrice(requestDTO.getPrice());
	        plan.setStudentLimit(requestDTO.getStudentLimit());
	        plan.setDescription(requestDTO.getDescription());
	        plan.setIsActive(requestDTO.getIsActive());

	        Plan updated = planRepository.save(plan);

	        return mapToResponse(updated);
	    }

	    @Override
	    public void deletePlan(Long planId) {

	        Plan plan = planRepository.findById(planId)
	                .orElseThrow(() -> new ResourseNotFoundException("Plan not found with id: " + planId));

	        planRepository.delete(plan);
	    }

	    // 🔥 Common mapper
	    private PlanResponseDTO mapToResponse(Plan plan) {

	        PlanResponseDTO dto = new PlanResponseDTO();
	        dto.setId(plan.getId());
	        dto.setPlanName(plan.getPlanName());
	        dto.setPrice(plan.getPrice());
	        dto.setStudentLimit(plan.getStudentLimit());
	        dto.setDescription(plan.getDescription());
	        dto.setIsActive(plan.getIsActive());

	        return dto;
	    }
}
