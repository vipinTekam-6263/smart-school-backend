package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.enums.StaffStatus;
import com.dollop.smartschoolbharat.request.StaffRequest;
import com.dollop.smartschoolbharat.response.StaffResponse;

public interface StaffService {
	   // ================= CREATE =================
    StaffResponse createStaff(StaffRequest request);

    // ================= READ =================
    StaffResponse getStaffById(Long staffId);

    StaffResponse getStaffByUserId(Long userId);

    List<StaffResponse> getStaffBySchool(Long schoolId);

    List<StaffResponse> getStaffByStaffType(Long staffTypeId);
    StaffResponse updateStaffStatus(Long staffId, StaffStatus status);
    // ================= UPDATE =================
}


