package com.nebulogic.OneHR.Model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "attendances")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "employeeId", nullable = false)
    private User user;

    //Only date
    private LocalDate attendanceDate;
    //Date and Time with no timezone
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private Double totalHoursWorked;

}
