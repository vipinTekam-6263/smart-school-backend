package com.dollop.smartschoolbharat.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.repository.DistrictRepository;
import com.dollop.smartschoolbharat.repository.SchoolRepository;
import com.dollop.smartschoolbharat.repository.StateRepository;
import com.dollop.smartschoolbharat.repository.StudentRepository;
import com.dollop.smartschoolbharat.repository.TeacherRepository;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.response.DashboardDto;
import com.dollop.smartschoolbharat.service.interfaces.DashboardService;
import com.dollop.smartschoolbharat.util.JwtUtils;
@Service
public class DashboardServiceImpl implements DashboardService{

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private StateRepository stateRepo;

    @Autowired
    private DistrictRepository districtRepo;

    @Autowired
    private SchoolRepository schoolRepo;
    
    
    @Autowired
    private TeacherRepository teacherRepo;

    @Autowired
    private StudentRepository studentRepo;

    @Override
    public DashboardDto getDashboardCounts(String token) {

        DashboardDto dto = new DashboardDto();

        // ✅ Role extract from token
        String role = jwtUtils.getRole(token);

        System.out.println("ROLE => " + role);

        // 🔥 SUPER ADMIN
        if ("SUPER_ADMIN".equals(role)) {

            dto.setTotalState(stateRepo.count());
            dto.setTotalDistrict(districtRepo.count());
            dto.setTotalSchool(schoolRepo.count());
            dto.setActiveUser(userRepo.count());
            dto.setRevenue(10000); // dummy or calculation
        }

        // 🔥 STATE ADMIN
        else if ("STATE_ADMIN".equals(role)) {

            // yaha stateId nikalna padega token se ya DB se
            dto.setTotalDistrict(districtRepo.count());
            dto.setTotalSchool(schoolRepo.count());
            
            dto.setTotalTeacher(teacherRepo.count());
            dto.setTotalStudent(studentRepo.count());
        }

        // 🔥 DISTRICT ADMIN
        else if ("DISTRICT_ADMIN".equals(role)) {

            dto.setTotalSchool(schoolRepo.count());
        }

        // 🔥 SCHOOL ADMIN
        else if ("SCHOOL_ADMIN".equals(role)) {

            dto.setActiveUser(userRepo.count());
        }

        return dto;
    }

	
}


