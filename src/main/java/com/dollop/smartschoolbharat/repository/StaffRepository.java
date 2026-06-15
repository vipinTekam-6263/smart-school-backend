package com.dollop.smartschoolbharat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.Staff;

public interface StaffRepository extends JpaRepository<Staff, Long> {
	Optional<Staff> findByIdAndIsDeletedFalse(Long id);

	Optional<Staff> findByUser_IdAndIsDeletedFalse(Long userId);

	List<Staff> findBySchool_IdAndIsDeletedFalse(Long schoolId);

	List<Staff> findByStaffType_IdAndIsDeletedFalse(Long staffTypeId);

}
