
package com.nebulogic.OneHR.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompleteOnboardingRequest {
    private String token;
    private String newPassword;
}