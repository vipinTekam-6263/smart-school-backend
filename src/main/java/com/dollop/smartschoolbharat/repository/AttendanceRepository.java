package com.dollop.smartschoolbharat.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dollop.smartschoolbharat.entity.Attendance;
import com.dollop.smartschoolbharat.enums.AttendanceStatus;


public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // 🔹 Prevent duplicate attendance
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
           "FROM Attendance a " +
           "WHERE a.studentClass.id = :studentClassId " +
           "AND a.attendanceDate = :attendanceDate " +
           "AND a.isDeleted = false")
    boolean existsByStudentClassIdAndAttendanceDateAndIsDeletedFalse(
            @Param("studentClassId") Long studentClassId,
            @Param("attendanceDate") LocalDate attendanceDate
    );

    // 🔹 Get attendance of student class for specific date
    @Query("SELECT a FROM Attendance a " +
           "WHERE a.studentClass.id = :studentClassId " +
           "AND a.attendanceDate = :attendanceDate " +
           "AND a.isDeleted = false")
    Optional<Attendance> findByStudentClassIdAndAttendanceDateAndIsDeletedFalse(
            @Param("studentClassId") Long studentClassId,
            @Param("attendanceDate") LocalDate attendanceDate
    );

    // 🔹 Get monthly attendance of student class
    @Query("SELECT a FROM Attendance a " +
           "WHERE a.studentClass.id = :studentClassId " +
           "AND a.attendanceDate BETWEEN :startDate AND :endDate " +
           "AND a.isDeleted = false")
    List<Attendance> findByStudentClassIdAndAttendanceDateBetweenAndIsDeletedFalse(
            @Param("studentClassId") Long studentClassId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // 🔹 Get attendance by date
    List<Attendance> findByAttendanceDate(LocalDate date);

    // 🔹 Get attendance by StudentClass
    List<Attendance> findByStudentClassId(Long studentClassId);

    // 🔹 Get attendance by id (soft delete safe)
    Optional<Attendance> findByIdAndIsDeletedFalse(Long id);

    List<Attendance> findByStudentClass_IdAndAttendanceDate(Long classId, LocalDate attendanceDate);

  //  List<Attendance> findBySection_IdAndAttendanceDate(Long sectionId, LocalDate date);
    List<Attendance> findByStudentClass_Section_IdAndAttendanceDate(Long sectionId, LocalDate date);
    
    long countByAttendanceDateAndStatus(LocalDate date, AttendanceStatus status);
}