package com.dollop.smartschoolbharat.controller;

import java.util.List;
import java.util.Map;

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

import com.dollop.smartschoolbharat.entity.SchoolClass;
import com.dollop.smartschoolbharat.service.interfaces.SchoolClassService;

import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class SchoolClassController {

    private final SchoolClassService schoolClassService;

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping
    public ResponseEntity<SchoolClass> createClass(
            @RequestBody SchoolClass schoolClass) {

        return ResponseEntity.ok(
                schoolClassService.createClass(schoolClass));
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<SchoolClass> getClassById(@PathVariable Long id) {

        return schoolClassService.getClassById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<SchoolClass>> getClassesBySchool(
            @PathVariable Long schoolId) {

        return ResponseEntity.ok(
                schoolClassService.getClassesBySchool(schoolId));
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<SchoolClass> updateClass(
            @PathVariable Long id,
            @RequestBody SchoolClass schoolClass) {

        return ResponseEntity.ok(
                schoolClassService.updateClass(id, schoolClass));
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteClass(@PathVariable Long id) {

        schoolClassService.deleteClass(id);

        return ResponseEntity.ok(
            Map.of("message", "Class deleted successfully")
        );
    }
}