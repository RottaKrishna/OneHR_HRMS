package com.nebulogic.OneHR.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "onboarding_tokens")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OnboardingToken {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(nullable = false, unique = true)
    private String tokenValue;
    
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime expiresAt;
    
    private LocalDateTime usedAt; // When token was used
    
    @Enumerated(EnumType.STRING)
    private TokenType tokenType;
    
    public enum TokenType {
        ONBOARDING_PASSWORD_SETUP
    }
    
    public boolean isValid() {
        return LocalDateTime.now().isBefore(expiresAt) && usedAt == null;
    }
}