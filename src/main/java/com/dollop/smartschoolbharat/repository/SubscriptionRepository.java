package com.dollop.smartschoolbharat.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.Subscription;
import com.dollop.smartschoolbharat.enums.UserStatus;

import io.lettuce.core.dynamic.annotation.Param;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long>{
    List<Subscription> findByStatus(UserStatus status);

    boolean existsBySchoolAndStatus(School school, UserStatus status);

    List<Subscription> findBySchool_IdAndStatus(Long schoolId, UserStatus status);
    List<Subscription> findByPlan_IdAndStatus(Long planId, UserStatus status);
    List<Subscription> findByStartDateBetween(LocalDate start, LocalDate end);
    List<Subscription> findBySchool_District_IdAndStatus(Long districtId, UserStatus status);
    @Query("SELECT s FROM Subscription s JOIN FETCH s.school sc LEFT JOIN FETCH sc.district JOIN FETCH s.plan")
    List<Subscription> findAllWithRelations();
    @Query("SELECT s FROM Subscription s " +
    	       "JOIN FETCH s.school sc " +
    	       "LEFT JOIN FETCH sc.district " +
    	       "JOIN FETCH s.plan " +
    	       "WHERE s.id = :id")
    	Optional<Subscription> findByIdWithRelations(@Param("id") Long id);
}
