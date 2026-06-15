package com.dollop.smartschoolbharat.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.dollop.smartschoolbharat.entity.StateAdmin;

import io.lettuce.core.dynamic.annotation.Param;

public interface StateAdminRepository extends JpaRepository<StateAdmin, Long> {
	boolean existsByState_Id(Long stateId);

    Optional<StateAdmin> findByUser_Id(Long userId);
    @Query("DELETE FROM StateAdmin sa WHERE sa.user.email = :email")
    void deleteByEmail(@Param("email")String email);

}
