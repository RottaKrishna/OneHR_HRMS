
package com.nebulogic.OneHR.repository;

import com.nebulogic.OneHR.Model.OnboardingToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OnboardingTokenRepository extends JpaRepository<OnboardingToken, Integer> {
    
    Optional<OnboardingToken> findByTokenValue(String tokenValue);
    
    Optional<OnboardingToken> findByUserIdAndTokenType(Integer userId, OnboardingToken.TokenType tokenType);
}