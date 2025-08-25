
package com.nebulogic.OneHR.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OnboardingResponse {
    private String message;
    private String onboardingLink;
    private String candidateEmail;
}