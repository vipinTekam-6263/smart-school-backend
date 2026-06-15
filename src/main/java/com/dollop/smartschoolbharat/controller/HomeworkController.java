package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dollop.smartschoolbharat.request.HomeworkRequest;
import com.dollop.smartschoolbharat.response.HomeworkDto;
import com.dollop.smartschoolbharat.service.interfaces.HomeworkService;
@RestController
@RequestMapping("/api/homework")
public class HomeworkController {

    @Autowired
    private HomeworkService homeworkService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<HomeworkDto> createHomework(
            @RequestBody HomeworkRequest homeworkRequest) {

        HomeworkDto response = homeworkService.createHomework(homeworkRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('TEACHER','PARENT','SCHOOL_ADMIN')")
    public ResponseEntity<List<HomeworkDto>> getHomework() {
        return ResponseEntity.ok(homeworkService.getHomework());
    }

    @GetMapping("/teacher")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<HomeworkDto>> getHomeworkByTeacher(
         ) {


        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        return ResponseEntity.ok(
            homeworkService.getHomeworkByTeacherUsername(username)
        );
    }

    @GetMapping("/teacher/{teacherId}/pending-count")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Long> getPendingHomeworkCount(
            @PathVariable Long teacherId) {

        return ResponseEntity.ok(
                homeworkService.getPendingHomeworkCount(teacherId)
        );
    }
    
    @PutMapping("/submit/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> submitHomework(@PathVariable Long id) {

        homeworkService.submitHomework(id);
        
        return ResponseEntity.ok("Homework submitted successfully");
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")

    public ResponseEntity<String> deleteHomework(@PathVariable Long id) {

        homeworkService.deleteHomework(id);

        return ResponseEntity.ok("Homework deleted successfully");
    }
}