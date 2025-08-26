package com.nebulogic.OneHR.Model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "leaves")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Leave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Or it can be UUID
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = true)
    private User userId;

    private Date fromDate;
    private Date toDate;

    private LeaveType leaveType;

    private String reason;

    //Added by Vamsi
    private Integer numberOfDays;

    private LeaveStatus leaveStatus;

    //Comment from Manager
    private String comment;


    //Both Date and Time (For reference, read Java time library)
    private LocalDateTime appliedAt;

    private LocalDateTime reviewedAt;

    //One Manager can apply many leaves
    @ManyToOne
    @JoinColumn(name = "reviewed_by", referencedColumnName = "id", nullable = true)
    private User reviewedBy;


    //Enums for this class
    //
    public enum LeaveType{
        Sick,
        Casual,
        Earned,
    }

    public enum LeaveStatus{
        Pending,
        Approved,
        Rejected,
        Cancelled,
    }
}

