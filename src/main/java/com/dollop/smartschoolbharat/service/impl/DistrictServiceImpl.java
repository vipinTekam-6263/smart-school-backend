package com.dollop.smartschoolbharat.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.District;
import com.dollop.smartschoolbharat.entity.States;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.DistrictRepository;
import com.dollop.smartschoolbharat.repository.StateRepository;
import com.dollop.smartschoolbharat.request.DistrictRegistrationRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.DistrictResponse;
import com.dollop.smartschoolbharat.service.interfaces.DistrictService;

@Service
@RequiredArgsConstructor
@Transactional
public class DistrictServiceImpl implements DistrictService {

    private final DistrictRepository districtRepository;
    private final StateRepository stateRepository;

    // ================= CREATE =================
    @Override
    public ApiResponse<Void> addDistrict(DistrictRegistrationRequest request) {

        States state = stateRepository
                .findByIdAndIsDeletedFalse(request.getStateId())
                .orElseThrow(() -> new ResourseNotFoundException("State not found"));

        boolean exists = districtRepository
                .existsByDistrictNameAndStateAndIsDeleted(
                        request.getDistrictName(),
                        state,
                        false);

        if (exists) {
            throw new ResourseAlreadyExistsException(
                    "District already exists in this state");
        }

        District district = District.builder()
                .districtName(request.getDistrictName())
                .state(state)
                .isDeleted(false)
                .build();

        districtRepository.save(district);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("District added successfully")
                .build();
    }

    // ================= GET ALL (Pagination) =================
    @Override
    @Transactional(readOnly = true)
    public Page<DistrictResponse> getAllDistricts(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return districtRepository
                .findByIsDeletedFalse(pageable)
                .map(this::mapToResponse);
    }

    // ================= GET BY ID =================
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<DistrictResponse> getDistrictById(Long districtId) {

        District district = districtRepository
                .findByIdAndIsDeletedFalse(districtId)
                .orElseThrow(() -> new ResourseNotFoundException("District not found"));

        return ApiResponse.<DistrictResponse>builder()
                .status(true)
                .message("District fetched successfully")
                .data(mapToResponse(district))
                .build();
    }

    // ================= UPDATE =================
    @Override
    public ApiResponse<Void> updateDistrict(Long districtId,
                                            DistrictRegistrationRequest request) {

        District district = districtRepository
                .findByIdAndIsDeletedFalse(districtId)
                .orElseThrow(() -> new ResourseNotFoundException("District not found"));

        States state = stateRepository
                .findByIdAndIsDeletedFalse(request.getStateId())
                .orElseThrow(() -> new ResourseNotFoundException("State not found"));

        boolean exists = districtRepository
                .existsByDistrictNameAndStateAndIsDeleted(
                        request.getDistrictName(),
                        state,
                        false);

        if (exists && !district.getDistrictName()
                .equalsIgnoreCase(request.getDistrictName())) {

            throw new ResourseAlreadyExistsException(
                    "District already exists in this state");
        }

        district.setDistrictName(request.getDistrictName());
        district.setState(state);

        districtRepository.save(district);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("District updated successfully")
                .build();
    }

    // ================= DELETE (Soft Delete) =================
    @Override
    public ApiResponse<Void> deleteDistrict(Long districtId) {

        District district = districtRepository
                .findByIdAndIsDeletedFalse(districtId)
                .orElseThrow(() -> new ResourseNotFoundException("District not found"));

        district.setIsDeleted(true);

        return ApiResponse.<Void>builder()
                .status(true)
                .message("District deleted successfully")
                .build();
    }

    // ================= MAPPER =================
    private DistrictResponse mapToResponse(District district) {

        return DistrictResponse.builder()
                .id(district.getId())
                .districtName(district.getDistrictName())
                .stateId(district.getState().getId())
                .stateName(district.getState().getStateName())
                .build();
    }
}