package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.request.PlanRequestDTO;
import com.dollop.smartschoolbharat.response.PlanResponseDTO;

public interface PlanService {
	 PlanResponseDTO createPlan(PlanRequestDTO requestDTO);

	    PlanResponseDTO updatePlan(Long planId, PlanRequestDTO requestDTO);

	    PlanResponseDTO getPlanById(Long planId);

	    List<PlanResponseDTO> getAllPlans();

	    void deletePlan(Long planId);
}
