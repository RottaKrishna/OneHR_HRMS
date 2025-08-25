package com.nebulogic.OneHR.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tokens")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Token {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(nullable = false, unique = true)
    private String tokenValue; // The actual JWT token string
    
    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user; // Which user this token belongs to
    
    @Enumerated(EnumType.STRING)
    private TokenType tokenType; // LOGIN, REFRESH, RESET_PASSWORD
    
    @Column(nullable = false)
    private LocalDateTime createdAt; // When token was created
    
    @Column(nullable = false)
    private LocalDateTime expiresAt; // When token expires
    
    private LocalDateTime revokedAt; // When token was revoked (null if active)
    
    // Enum for token types
    public enum TokenType {
        LOGIN,
        REFRESH,
        RESET_PASSWORD
    }
    
    // Helper method to check if token is expired
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    // Helper method to check if token is revoked
    public boolean isRevoked() {
        return revokedAt != null;
    }
    
    // Helper method to check if token is valid
    public boolean isValid() {
        return !isExpired() && !isRevoked();
    }
}
