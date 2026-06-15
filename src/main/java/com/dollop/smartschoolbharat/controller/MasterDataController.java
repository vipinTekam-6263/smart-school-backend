package com.dollop.smartschoolbharat.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.service.impl.SectionServiceImpl;
import com.dollop.smartschoolbharat.service.interfaces.AcademicYearService;
import com.dollop.smartschoolbharat.service.interfaces.SchoolClassService;
import com.dollop.smartschoolbharat.service.interfaces.SectionService;
import com.dollop.smartschoolbharat.service.interfaces.TeacherService;

@RestController
@RequestMapping("/api/master-data")
public class MasterDataController {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private SchoolClassService schoolClassService;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private AcademicYearService academicYearService;

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','SUPER_ADMIN')")
    @GetMapping("/teacher-assign")
    public ResponseEntity<Map<String, Object>> getData( @PathVariable Long schoolId) {

        Map<String, Object> data = new HashMap<>();

        data.put("teachers",
                teacherService.getAllTeachers(0, 50).getContent());
        data.put("classes", schoolClassService.getClassesBySchool(schoolId));
        data.put("sections", sectionService.getAllSections(schoolId));
        data.put("academicYears", academicYearService.getAll());

        return ResponseEntity.ok(data);
    }
}