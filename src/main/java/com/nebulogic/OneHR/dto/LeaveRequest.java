package com.nebulogic.OneHR.dto;


import com.nebulogic.OneHR.Model.Leave;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequest {

    private Integer userId;
    private Date fromDate;
    private Date toDate;
    private Leave.LeaveType LeaveType;
    private String reason;
    private Integer numberOfDays;

}
