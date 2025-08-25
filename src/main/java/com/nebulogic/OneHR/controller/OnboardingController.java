
package com.nebulogic.OneHR.controller;

import com.nebulogic.OneHR.dto.CompleteOnboardingRequest;
import com.nebulogic.OneHR.dto.InitiateOnboardingRequest;
import com.nebulogic.OneHR.dto.OnboardingResponse;
import com.nebulogic.OneHR.service.OnboardingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/onboarding")
@CrossOrigin(origins = "*")
public class OnboardingController {
    
    @Autowired
    private OnboardingService onboardingService;
    
    @PostMapping("/initiate")
    public ResponseEntity<OnboardingResponse> initiateOnboarding(
            @Valid @RequestBody InitiateOnboardingRequest request) {
        try {
            OnboardingResponse response = onboardingService.initiateOnboarding(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    @PostMapping("/complete")
public ResponseEntity<String> completeOnboarding(
        @Valid @RequestBody CompleteOnboardingRequest request) {
    try {
        onboardingService.completeOnboarding(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok("Onboarding completed successfully. You can now login with your new password.");
    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Onboarding failed: " + e.getMessage());
    }
}
}