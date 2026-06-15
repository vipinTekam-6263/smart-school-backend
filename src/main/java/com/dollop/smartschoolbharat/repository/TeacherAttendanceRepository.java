package com.dollop.smartschoolbharat.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dollop.smartschoolbharat.entity.SchoolClass;
import com.dollop.smartschoolbharat.entity.Section;
import com.dollop.smartschoolbharat.entity.Student;
import com.dollop.smartschoolbharat.entity.Teacher;
import com.dollop.smartschoolbharat.entity.TeacherAttendance;
import com.dollop.smartschoolbharat.response.TeacherAttendanceResponse;

public interface TeacherAttendanceRepository extends JpaRepository<TeacherAttendance, Long> {

    // ✅ Teacher ke liye particular date ka attendance
    List<TeacherAttendance> findByTeacherAndAttendanceDate(Teacher teacher, LocalDate date);

    // ✅ Class aur Section ke liye date ka attendance
    List<TeacherAttendance> findBySchoolClassAndSectionAndAttendanceDate(SchoolClass schoolClass, Section section, LocalDate date);

    // ✅ Specific student ka attendance
    List<TeacherAttendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate date);

    // ✅ Pagination ke sath Class + Section attendance fetch
    List<TeacherAttendance> findBySchoolClassIdAndSectionId(Long classId, Long sectionId, Pageable pageable);

    // ✅ Duplicate check: Teacher + Class + Section + Student + Date
    Optional<TeacherAttendance> findByTeacherAndSchoolClassAndSectionAndStudentAndAttendanceDate(
            Teacher teacher,
            SchoolClass schoolClass,
            Section section,
            Student student,
            LocalDate attendanceDate
    );

    // ✅ Duplicate check ignoring self (update scenario)
    boolean existsByTeacherAndSchoolClassAndSectionAndStudentAndAttendanceDateAndIdNot(
            Teacher teacher,
            SchoolClass schoolClass,
            Section section,
            Student student,
            LocalDate attendanceDate,
            Long id
    );

    // ✅ Simple exists check for Teacher + Class + Section + Date
    boolean existsByTeacherAndSchoolClassAndSectionAndAttendanceDate(
            Teacher teacher,
            SchoolClass schoolClass,
            Section section,
            LocalDate attendanceDate
    );
}