package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.request.StateRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.StateResponse;

public interface StateService {
    ApiResponse<Void> addState(StateRequest request);

    // ✅ GET ALL STATES
    ApiResponse<List<StateResponse>> getAllStates();

    // ✅ GET STATE BY ID
    ApiResponse<StateResponse> getStateById(Long id);

    // ✅ UPDATE STATE
    ApiResponse<Void> updateState(Long id, StateRequest request);

    // ✅ DELETE STATE
    ApiResponse<Void> deleteState(Long id);

    // ✅ COUNT STATES
    ApiResponse<Long> getTotalStates();
    
    public ApiResponse<List<StateResponse>> searchStates(String query) ;
    public ApiResponse<Void> bulkDeleteStates(List<Long> ids);
    public ApiResponse<Boolean> checkStateExists(String stateName);
}
