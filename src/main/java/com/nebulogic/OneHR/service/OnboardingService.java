package com.nebulogic.OneHR.service;

import com.nebulogic.OneHR.Model.OnboardingToken;
//import com.nebulogic.OneHR.Model.Team;
import com.nebulogic.OneHR.Model.User;
import com.nebulogic.OneHR.dto.InitiateOnboardingRequest;
import com.nebulogic.OneHR.dto.OnboardingResponse;
import com.nebulogic.OneHR.PasswordHashGenerator;
import com.nebulogic.OneHR.repository.OnboardingTokenRepository;
//import com.nebulogic.OneHR.repository.TeamRepository;
import com.nebulogic.OneHR.repository.UserRepository;
import com.nebulogic.OneHR.util.JwtUtil;
import com.nebulogic.OneHR.service.EmailService;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class OnboardingService {
    
    @Autowired
    private UserRepository userRepository;
    
   /*  @Autowired
    private TeamRepository teamRepository;*/
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private OnboardingTokenRepository onboardingTokenRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public OnboardingResponse initiateOnboarding(InitiateOnboardingRequest request) {
        // Validate required fields
        validateRequiredFields(request);
        
        // Check if employee ID already exists
        if (userRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new RuntimeException("Employee ID already exists");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // Create new user (candidate)
        User candidate = new User();
        candidate.setName(request.getName());
        candidate.setEmployeeId(request.getEmployeeId());
        candidate.setEmail(request.getEmail());
        candidate.setPersonalEmail(request.getPersonalEmail());
        candidate.setPhone(request.getPhone());
        
        // Parse dates
        if (request.getDob() != null) {
            candidate.setDob(LocalDate.parse(request.getDob()));
        }
        if (request.getDoj() != null) {
            candidate.setDoj(LocalDate.parse(request.getDoj()));
        }
        
        // Set role and designation
        candidate.setRole(User.Role.valueOf(request.getRole()));
        candidate.setDesignation(User.Designation.valueOf(request.getDesignation()));
        
        // Set team if provided
        /*if (request.getTeamId() != null) {
            Team team = teamRepository.findById(request.getTeamId())
                .orElseThrow(() -> new RuntimeException("Team not found"));
            candidate.setTeam(team);
        }*/
        
        // Set reporting manager if provided
        /*if (request.getReportingManagerId() != null) {
            User manager = userRepository.findById(request.getReportingManagerId())
                .orElseThrow(() -> new RuntimeException("Reporting manager not found"));
            candidate.setReportingManager(manager);
        }   */
        
        // Set initial status
        candidate.setIsActive(false); // Not active until onboarding is complete
        candidate.setIsTeamLead(false);
        
        // Save candidate
        userRepository.save(candidate);
        
        // Generate onboarding token for password setup
        String onboardingToken = generateOnboardingToken(candidate);
        
        // Create onboarding token entity
        OnboardingToken tokenEntity = new OnboardingToken();
        tokenEntity.setTokenValue(onboardingToken);
        tokenEntity.setUser(candidate);
        tokenEntity.setTokenType(OnboardingToken.TokenType.ONBOARDING_PASSWORD_SETUP);
        tokenEntity.setCreatedAt(LocalDateTime.now());
        tokenEntity.setExpiresAt(LocalDateTime.now().plusHours(24)); // 24 hours
        
        onboardingTokenRepository.save(tokenEntity);
        
        // Generate onboarding link
        String onboardingLink = "http://localhost:3000/onboarding/complete?token=" + onboardingToken;
        
        // Send onboarding email with password setup link
        sendOnboardingEmail(candidate.getEmail(), onboardingLink, candidate.getName());
        
        return new OnboardingResponse(
            "Candidate onboarding initiated successfully. Password setup email sent.",
            onboardingLink,
            candidate.getEmail()
        );
    }
    
    public void completeOnboarding(String token, String newPassword) {
        // Find onboarding token
        // Find onboarding token
    Optional<OnboardingToken> tokenOptional = onboardingTokenRepository.findByTokenValue(token);

    if (tokenOptional.isEmpty()) {
    throw new RuntimeException("Invalid onboarding token");
    }

    OnboardingToken onboardingToken = tokenOptional.get();
        
        // Check if token is valid
        if (!onboardingToken.isValid()) {
            throw new RuntimeException("Invalid or expired onboarding token");
        }
        
        User user = onboardingToken.getUser();
        
        // Hash the new password
        String newPasswordHash = PasswordHashGenerator.encodePassword(newPassword);
        
        // Update user's password
        user.setPassword(newPasswordHash);
        user.setIsActive(true); // Activate the user
        
        userRepository.save(user);
        
        // Mark token as used
        onboardingToken.setUsedAt(LocalDateTime.now());
        onboardingTokenRepository.save(onboardingToken);
        
        // Send welcome email
        sendWelcomeEmail(user.getEmail(), user.getName());
    }
    
    private void validateRequiredFields(InitiateOnboardingRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new RuntimeException("Name is required");
        }
        if (request.getEmployeeId() == null ) {
            throw new RuntimeException("Employee ID is required");
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }
        if (request.getDoj() == null || request.getDoj().trim().isEmpty()) {
            throw new RuntimeException("Date of joining is required");
        }
        if (request.getRole() == null || request.getRole().trim().isEmpty()) {
            throw new RuntimeException("Role is required");
        }
        if (request.getDesignation() == null || request.getDesignation().trim().isEmpty()) {
            throw new RuntimeException("Designation is required");
        }
    }
    
    private String generateOnboardingToken(User candidate) {
        // Generate a unique token for onboarding
        return UUID.randomUUID().toString();
    }
    
    private void sendOnboardingEmail(String email, String onboardingLink, String candidateName) {
        String subject = "Welcome to OneHR - Complete Your Onboarding";
        String emailContent = """
            Hello %s,
            
            Welcome to OneHR! Your onboarding has been initiated.
            
            To complete your onboarding, please click the link below to set your password:
            %s
            
            This link will expire in 24 hours.
            
            After setting your password, you can login to OneHR with your email and new password.
            
            Best regards,
            OneHR Team
            """.formatted(candidateName, onboardingLink);
        
        // Send email via EmailService
        emailService.sendOnboardingEmail(email, subject, emailContent);
    }
    
    private void sendWelcomeEmail(String email, String candidateName) {
        String subject = "Welcome to OneHR - Onboarding Complete!";
        String emailContent = """
            Hello %s,
            
            Congratulations! Your onboarding is now complete.
            
            You can now login to OneHR using your email and the password you just set.
            
            Welcome to the team!
            
            Best regards,
            OneHR Team
            """.formatted(candidateName);
        
        // Send email via EmailService
        emailService.sendWelcomeEmail(email, subject, emailContent);
    }
}