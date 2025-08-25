package com.nebulogic.OneHR.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveResponse {
    private Integer leaveId;
    private String employeeName;
    private String leaveType;
    private String fromDate;
    private String toDate;
    private String reason;
    private Integer numberOfDays;
    private String appliedOn;

    //Not available for pending leave call
    private String comment;
    private String leaveStatus;
    private String reviewedOn;
    private String reviewedBy;

}
