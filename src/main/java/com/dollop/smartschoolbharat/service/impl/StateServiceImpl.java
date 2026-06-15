package com.dollop.smartschoolbharat.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.States;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.StateRepository;
import com.dollop.smartschoolbharat.request.StateRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.StateResponse;
import com.dollop.smartschoolbharat.service.interfaces.StateService;

@Service
public class StateServiceImpl implements StateService{

    private final AuthenticationManager authenticationManager;

	
	@Autowired
	private StateRepository stateRepository;

    StateServiceImpl(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }
	@Override
	public ApiResponse<Void> addState(StateRequest request) {
		  if (request.getStateName() == null || request.getStateName().trim().isEmpty()) {
	            return ApiResponse.<Void>builder()
	                    .status(false)
	                    .message("State name is required")
	                    .build();
	        }

	        boolean exists = stateRepository.findBystateName(request.getStateName().trim()).isPresent();
	        if (exists) {
	            throw new ResourseAlreadyExistsException("State '" + request.getStateName() + "' already exists");
	        }
	        States state = States.builder()
	                .stateName(request.getStateName().trim())
	                .isDeleted(false)
	                .build();
	        stateRepository.save(state);

	        return ApiResponse.<Void>builder()
	                .status(true)
	                .message("State added successfully")
	                .build();
	    }
	@Override
	public ApiResponse<Long> getTotalStates() {
	    long count = stateRepository.countByIsDeletedFalse(); // only non-deleted states
	    return ApiResponse.<Long>builder()
	            .status(true)
	            .message("Total states fetched")
	            .data(count)
	            .build();
	}

	@Override
	public ApiResponse<List<StateResponse>> getAllStates() {
	    List<States> states = stateRepository.findAll()
	            .stream()
	            .filter(s -> !Boolean.TRUE.equals(s.getIsDeleted())) // 🔥 FIX
	            .toList();

	    List<StateResponse> response = states.stream()
	            .map(s -> StateResponse.builder()
	                    .id(s.getId())
	                    .stateName(s.getStateName())
	                    .build())
	            .toList();

	    return ApiResponse.<List<StateResponse>>builder()
	            .status(true)
	            .message("States fetched successfully")
	            .data(response)
	            .build();
	}
	@Override
	public ApiResponse<StateResponse> getStateById(Long id) {
		States state = stateRepository.findById(id)
	            .orElseThrow(() -> new ResourseNotFoundException("State not found with id: " + id));

	    // 🔥 FIXED NULL SAFE CHECK
	    if (Boolean.TRUE.equals(state.getIsDeleted())) {
	        throw new ResourseNotFoundException("State is deleted");
	    }

	    StateResponse response = StateResponse.builder()
	            .id(state.getId())
	            .stateName(state.getStateName())
	            .build();

	    return ApiResponse.<StateResponse>builder()
	            .status(true)
	            .message("State fetched successfully")
	            .data(response)
	            .build();
	}
	@Override
	public ApiResponse<Void> updateState(Long id, StateRequest request) {
		 States state = stateRepository.findById(id)
		            .orElseThrow(() -> new ResourseNotFoundException("State not found with id: " + id));

		    // 🔥 FIXED: isDeleted issue (null safe)
		    if (Boolean.TRUE.equals(state.getIsDeleted())) {
		        throw new ResourseNotFoundException("Cannot update deleted state");
		    }

		    // 🔥 VALIDATION
		    if (request.getStateName() == null || request.getStateName().trim().isEmpty()) {
		        throw new IllegalArgumentException("State name cannot be empty");
		    }

		    String newStateName = request.getStateName().trim();

		    // 🔥 DUPLICATE CHECK (ignore same id)
		    boolean exists = stateRepository
		            .findBystateName(newStateName)
		            .filter(s -> !s.getId().equals(id))
		            .isPresent();

		    if (exists) {
		        throw new ResourseAlreadyExistsException("State already exists: " + newStateName);
		    }

		    // 🔥 UPDATE
		    state.setStateName(newStateName);

		    stateRepository.save(state);

		    return ApiResponse.<Void>builder()
		            .status(true)
		            .message("State updated successfully")
		            .build();
		    }
	@Override
	public ApiResponse<Void> deleteState(Long id) {
		 States state = stateRepository.findById(id)
		            .orElseThrow(() -> new ResourseNotFoundException("State not found with id: " + id));

		    // ✅ SAFE NULL + BOOLEAN CHECK
		    if (Boolean.TRUE.equals(state.getIsDeleted())) {
		        throw new ResourseNotFoundException("State already deleted");
		    }

		    // 🔥 SOFT DELETE
		    state.setIsDeleted(true);
		    stateRepository.save(state);

		    return ApiResponse.<Void>builder()
		            .status(true)
		            .message("State deleted successfully")
		            .build();
		}
	@Override
	public ApiResponse<List<StateResponse>> searchStates(String query) {
		  List<States> states = stateRepository
		            .findByStateNameContainingIgnoreCaseAndIsDeletedFalse(query);

		    List<StateResponse> response = states.stream()
		            .map(s -> StateResponse.builder()
		                    .id(s.getId())
		                    .stateName(s.getStateName())
		                    .build())
		            .toList();

		    return ApiResponse.<List<StateResponse>>builder()
		            .status(true)
		            .message("Search results fetched successfully")
		            .data(response)
		            .build();
	}
	@Override
	public ApiResponse<Void> bulkDeleteStates(List<Long> ids) {
		  List<States> states = stateRepository.findAllById(ids);

		    if (states.isEmpty()) {
		        throw new ResourseNotFoundException("No states found for given ids");
		    }

		    for (States state : states) {
		        state.setIsDeleted(true);
		    }

		    stateRepository.saveAll(states);

		    return ApiResponse.<Void>builder()
		            .status(true)
		            .message("States deleted successfully")
		            .build();
	}
	@Override
	public ApiResponse<Boolean> checkStateExists(String stateName) {
		   boolean exists = stateRepository
		            .existsByStateNameIgnoreCaseAndIsDeletedFalse(stateName);

		    return ApiResponse.<Boolean>builder()
		            .status(true)
		            .message("State existence checked")
		            .data(exists)
		            .build();
	}
		
		
	}


