package com.nebulogic.OneHR.controller;

import com.nebulogic.OneHR.dto.ChangePasswordRequest;
import com.nebulogic.OneHR.dto.ForgotPasswordRequest;
import com.nebulogic.OneHR.dto.LoginRequest;
import com.nebulogic.OneHR.dto.LoginResponse;
import com.nebulogic.OneHR.dto.ResetPasswordRequest;
import com.nebulogic.OneHR.service.AuthenticationService;
import com.nebulogic.OneHR.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;  // ✅ CORRECT import

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*") // Allow all origins for testing
public class AuthenticationController {
    
    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authenticationService.login(loginRequest);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Return 401 for authentication failures
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            // Extract token from "Bearer <token>" format
            String token = authorizationHeader.replace("Bearer ", "");
            authenticationService.logout(token);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @PostMapping("/change-password")
public ResponseEntity<Void> changePassword(
        @RequestHeader("Authorization") String authorizationHeader,
        @Valid @RequestBody ChangePasswordRequest request) {
    try {
        // Extract token from "Bearer <token>" format
        String token = authorizationHeader.replace("Bearer ", "");
        
        // Extract user email from token
        String userEmail = jwtUtil.extractEmail(token);
        
        // Change password
        authenticationService.changePassword(userEmail, request);
        
        return ResponseEntity.ok().build();
    } catch (RuntimeException e) {
        if (e.getMessage().equals("Current password is incorrect")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
@PostMapping("/forgot-password")
public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
    try {
        authenticationService.forgotPassword(request.getEmail());
        return ResponseEntity.ok().build();
    } catch (Exception e) {
        // Don't reveal if email exists or not (security best practice)
        return ResponseEntity.ok().build();
    }
}

@PostMapping("/reset-password")
public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
    try {
        authenticationService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok().build();
    } catch (RuntimeException e) {
        if (e.getMessage().contains("Invalid") || e.getMessage().contains("expired")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}

}