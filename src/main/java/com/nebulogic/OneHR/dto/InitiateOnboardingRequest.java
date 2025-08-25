
package com.nebulogic.OneHR.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InitiateOnboardingRequest {
    private String name;
    private Integer employeeId;
    private String email;
    private String personalEmail;
    private String phone;
    private String dob;
    private String doj;
    //private Integer teamId;
    private String designation;
    private String role;
    //private Integer reportingManagerId;
}