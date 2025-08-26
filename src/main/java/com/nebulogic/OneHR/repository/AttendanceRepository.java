package com.nebulogic.OneHR.repository;

import com.nebulogic.OneHR.Model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {
    
    // Find attendance records by user ID
    @Query("SELECT a FROM Attendance a WHERE a.user.employeeId = :userId ORDER BY a.attendanceDate DESC")
    List<Attendance> findByUserIdOrderByAttendanceDateDesc(@Param("userId") Integer userId);
    // Find attendance records by user ID and date range
    @Query("SELECT a FROM Attendance a WHERE a.user.employeeId = :userId AND a.attendanceDate BETWEEN :startDate AND :endDate ORDER BY a.attendanceDate DESC")
List<Attendance> findByUserIdAndDateRange(@Param("userId") Integer userId, 
                                         @Param("startDate") LocalDate startDate, 
                                         @Param("endDate") LocalDate endDate);

@Query("SELECT a FROM Attendance a WHERE a.user.employeeId = :userId AND YEAR(a.attendanceDate) = :year ORDER BY a.attendanceDate DESC")
List<Attendance> findByUserIdAndYear(@Param("userId") Integer userId, @Param("year") int year);

@Query("SELECT a FROM Attendance a WHERE a.user.employeeId = :userId AND YEAR(a.attendanceDate) = :year AND MONTH(a.attendanceDate) = :month ORDER BY a.attendanceDate DESC")
List<Attendance> findByUserIdAndYearAndMonth(@Param("userId") Integer userId, 
                                            @Param("year") int year, 
                                            @Param("month") int month);
}