package com.dollop.smartschoolbharat.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dollop.smartschoolbharat.entity.DistrictAdmin;

public interface DistrictAdminRepository extends JpaRepository<DistrictAdmin, Long> {

    // 🔹 Check if district already has admin
    boolean existsByDistrict_Id(Long districtId);
    
    Optional<DistrictAdmin> findByUser_Id(Long userId);

    // 🔹 Find by user email or mobile
    @Query("SELECT d FROM DistrictAdmin d " +
           "WHERE d.user.email = :email OR d.user.mobile = :mobile")
    Optional<DistrictAdmin> findByEmailOrMobile(@Param("email") String email,
                                                @Param("mobile") String mobile);

    // 🔹 Filter by district id
    Page<DistrictAdmin> findByDistrict_Id(Long districtId, Pageable pageable);

    // 🔹 Search by name and district
    @Query("SELECT d FROM DistrictAdmin d " +
           "WHERE (:name IS NULL OR LOWER(d.user.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND (:districtId IS NULL OR d.district.id = :districtId)")
    Page<DistrictAdmin> search(@Param("name") String name,
                               @Param("districtId") Long districtId,
                               Pageable pageable);

    // 🔹 Search only by name
    @Query("SELECT d FROM DistrictAdmin d " +
           "WHERE LOWER(d.user.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<DistrictAdmin> findByUser_NameContainingIgnoreCase(@Param("name") String name,
                                                       Pageable pageable);
}