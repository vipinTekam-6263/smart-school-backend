package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.Parent;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.User;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUser_IdAndIsDeletedFalse(Long userId);

    boolean existsByAdmissionNoAndIsDeletedFalse(String admissionNo);

    Optional<Student> findByIdAndSchool_IdAndIsDeletedFalse(
            Long studentId,
            Long schoolId
    );

    Page<Student> findBySchool_IdAndIsDeletedFalse(
            Long schoolId,
            Pageable pageable
    );
    
    Page<Student> findByIsDeletedFalse(Pageable pageable);

	Optional<User> findByUserId(Long id);

	Optional<Student> findByUser_Id(Long id);
	
	List<Student> findByParent(Parent parent);
	
	long countByIsDeletedFalse();
	

}
