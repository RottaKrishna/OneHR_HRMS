package com.nebulogic.OneHR.service;

import com.nebulogic.OneHR.PasswordHashGenerator;
import com.nebulogic.OneHR.Model.Token;
import com.nebulogic.OneHR.Model.User;
import com.nebulogic.OneHR.dto.ChangePasswordRequest;
import com.nebulogic.OneHR.dto.LoginRequest;
import com.nebulogic.OneHR.dto.LoginResponse;
import com.nebulogic.OneHR.repository.TokenRepository;
import com.nebulogic.OneHR.repository.UserRepository;
import com.nebulogic.OneHR.util.JwtUtil;

import org.hibernate.mapping.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;


@Service
@Transactional
public class AuthenticationService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TokenRepository tokenRepository;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public LoginResponse login(LoginRequest loginRequest) {
        System.out.println("=== LOGIN DEBUG ===");
        System.out.println("Email: " + loginRequest.getEmail());
        System.out.println("Input password: " + loginRequest.getPassword());
        
        // Find user by email
        Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());
        
        if (userOptional.isEmpty()) {
            System.out.println("❌ User not found");
            throw new RuntimeException("Invalid email or password");
        }
        
        User user = userOptional.get();
        System.out.println("✅ User found: " + user.getName());
        System.out.println("Stored password hash: " + user.getPassword());
        
        // Check if user is active
        if (!user.getIsActive()) {
            System.out.println("❌ User deactivated");
            throw new RuntimeException("User account is deactivated");
        }
        
        // DEBUG: Test BCrypt manually
        System.out.println("=== BCrypt TEST ===");
        BCryptPasswordEncoder testEncoder = new BCryptPasswordEncoder();
        boolean testMatch = testEncoder.matches(loginRequest.getPassword(), user.getPassword());
        System.out.println("BCrypt test result: " + testMatch);
        System.out.println("Input: " + loginRequest.getPassword());
        System.out.println("Hash: " + user.getPassword());
        
        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            System.out.println("❌ Password verification failed");
            throw new RuntimeException("Invalid email or password");
        }
        
        System.out.println("✅ Password verified successfully");
        
        // Generate JWT token
        String jwtToken = jwtUtil.generateToken(user.getEmail(), user.getEmployeeId());
    
        
        // Create and save token entity
        Token token = new Token();
        token.setTokenValue(jwtToken);
        token.setUser(user);
        token.setTokenType(Token.TokenType.LOGIN);
        token.setCreatedAt(LocalDateTime.now());
        token.setExpiresAt(LocalDateTime.now().plusHours(8));
        
        tokenRepository.save(token);
        
        // Return login response
        return new LoginResponse(jwtToken);
    }
    
    public void logout(String tokenValue) {
        Optional<Token> tokenOptional = tokenRepository.findByTokenValue(tokenValue);
        
        if (tokenOptional.isPresent()) {
            Token token = tokenOptional.get();
            token.setRevokedAt(LocalDateTime.now());
            tokenRepository.save(token);
        }
    }
    
    public boolean validateToken(String tokenValue) {
        Optional<Token> tokenOptional = tokenRepository.findByTokenValue(tokenValue);
        
        if (tokenOptional.isEmpty()) {
            return false;
        }
        
        Token token = tokenOptional.get();
        return token.isValid();
    }
    public void changePassword(String userEmail, ChangePasswordRequest request) {
        // Find user by email
        Optional<User> userOptional = userRepository.findByEmail(userEmail);
        
        if (userOptional.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        
        User user = userOptional.get();
        
        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        
        // Hash the new password using PasswordHashGenerator
        String newPasswordHash = PasswordHashGenerator.encodePassword(request.getNewPassword());
        
        // Update user's password
        user.setPassword(newPasswordHash);
        userRepository.save(user);
        
        // Revoke all existing tokens for this user (force re-login)
        java.util.List<Token> userTokens = tokenRepository.findValidTokensByUserId(user.getId(), LocalDateTime.now());
        for (Token token : userTokens) {
            token.setRevokedAt(LocalDateTime.now());
            tokenRepository.save(token);
        }
    }
    

public void forgotPassword(String email) {
    // Find user by email
    Optional<User> userOptional = userRepository.findByEmail(email);
    
    if (userOptional.isEmpty()) {
        // Don't reveal if email exists or not (security best practice)
        return;
    }
    
    User user = userOptional.get();
    
    // Generate reset token
    String resetToken = jwtUtil.generateToken(user.getEmail(), user.getId());
    
    // Create and save reset token
    Token token = new Token();
    token.setTokenValue(resetToken);
    token.setUser(user);
    token.setTokenType(Token.TokenType.RESET_PASSWORD);
    token.setCreatedAt(LocalDateTime.now());
    token.setExpiresAt(LocalDateTime.now().plusHours(24)); // 24 hours
    
    tokenRepository.save(token);
    
    // Generate reset link
    String resetLink = "http://localhost:3000/reset-password?token=" + resetToken;
    
    // Send email
    emailService.sendPasswordResetEmail(email, resetLink);
}

    public void resetPassword(String token, String newPassword) {
    // Find token in database
    Optional<Token> tokenOptional = tokenRepository.findByTokenValue(token);
    
    if (tokenOptional.isEmpty()) {
        throw new RuntimeException("Invalid reset token");
    }
    
    Token resetToken = tokenOptional.get();
    
    // Check if token is valid and of correct type
    if (!resetToken.isValid() || resetToken.getTokenType() != Token.TokenType.RESET_PASSWORD) {
        throw new RuntimeException("Invalid or expired reset token");
    }
    
    User user = resetToken.getUser();
    
    // Hash new password
    String newPasswordHash = PasswordHashGenerator.encodePassword(newPassword);
    
    // Update user's password
    user.setPassword(newPasswordHash);
    userRepository.save(user);
    
    // Delete the reset token (one-time use)
    tokenRepository.delete(resetToken);
    // Revoke all existing login tokens for this user
    java.util.List<Token> loginTokens = tokenRepository.findValidTokensByUserId(user.getId(), LocalDateTime.now());
    for (Token loginToken : loginTokens) {
        if (loginToken.getTokenType() == Token.TokenType.LOGIN) {
            loginToken.setRevokedAt(LocalDateTime.now());
            tokenRepository.save(loginToken);
        }
    }
}
}