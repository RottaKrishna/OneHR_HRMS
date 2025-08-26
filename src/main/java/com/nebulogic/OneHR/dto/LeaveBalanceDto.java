package com.nebulogic.OneHR.dto;

import com.nebulogic.OneHR.Model.Leave;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalanceDto {

    private Leave.LeaveType leaveType;
    private Integer totalnumberOfDays;
    private Integer remainingNumberOfDays;
    private Integer usedNumberOfDays;
}
