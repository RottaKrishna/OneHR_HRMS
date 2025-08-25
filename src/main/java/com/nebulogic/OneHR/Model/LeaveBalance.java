package com.nebulogic.OneHR.Model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "leave_balances")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveBalance {

    //So I guess the User themselve must be PK
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;


    //Also One User maps to multiple Leave Balance
    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private Leave.LeaveType leaveType;

    @Column(nullable = false)
    private Integer availableDays;

    @Column(nullable = false)
    private Integer totalDays;

    private LocalDateTime updatedAt;
}
