package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;
import java.util.Optional;

import com.dollop.smartschoolbharat.request.StaffTypeRequest;
import com.dollop.smartschoolbharat.response.StaffTypeResponse;

public interface StaffTypeService {

    // CREATE
    StaffTypeResponse createStaffType(StaffTypeRequest request);

    // GET BY ID
    Optional<StaffTypeResponse> getStaffTypeById(Long id);

    // GET ALL BY SCHOOL
    List<StaffTypeResponse> getStaffTypesBySchool(Long schoolId);

    // GET ACTIVE BY SCHOOL
    List<StaffTypeResponse> getActiveStaffTypesBySchool(Long schoolId);
}
