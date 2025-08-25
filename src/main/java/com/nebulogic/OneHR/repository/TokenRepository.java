package com.nebulogic.OneHR.repository;

import com.nebulogic.OneHR.Model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Integer> {
    
    // Find token by its value
    Optional<Token> findByTokenValue(String tokenValue);
    
    // Find all valid tokens for a user
    @Query("SELECT t FROM Token t WHERE t.user.id = :userId AND t.revokedAt IS NULL AND t.expiresAt > :currentTime")
    List<Token> findValidTokensByUserId(@Param("userId") Integer userId, @Param("currentTime") LocalDateTime currentTime);
    
    // Find all expired tokens
    @Query("SELECT t FROM Token t WHERE t.expiresAt < :currentTime")
    List<Token> findExpiredTokens(@Param("currentTime") LocalDateTime currentTime);
    
    // Find all revoked tokens
    List<Token> findByRevokedAtIsNotNull();
    
    // Delete expired tokens
    void deleteByExpiresAtBefore(LocalDateTime currentTime);
}