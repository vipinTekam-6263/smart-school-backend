package com.dollop.smartschoolbharat.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.Teacher;
import com.dollop.smartschoolbharat.entity.User;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

	   boolean existsByUser_Id(Long userId);

	    boolean existsBySchool_Id(Long schoolId);

	    Optional<Teacher> findByUser_Id(Long userId);

	    Optional<Teacher> findByUser_Email(String email);

	    Optional<Teacher> findByUser(User user);
	    long countByIsDeletedFalse();
}