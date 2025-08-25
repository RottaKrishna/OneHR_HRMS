package com.nebulogic.OneHR;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    
    // Static method that can be called from other classes
    public static String encodePassword(String plainPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.encode(plainPassword);
    }
    
    // Test method (keep existing)
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        //String storedHash = "$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1JKyQrM0yCrG";
        String inputPassword = "password";
        
        //boolean matches = encoder.matches(inputPassword, storedHash);
        //System.out.println("Hash: " + storedHash);
        System.out.println("Password: " + inputPassword);
       //System.out.println("Matches: " + matches);
        
        // Generate a new hash for comparison
        String newHash = encoder.encode("password");
        System.out.println("New hash: " + newHash);
        System.out.println("New hash matches: " + encoder.matches("password", newHash));
        
        // Test the new method
        String encodedPassword = encodePassword("testpassword");
        System.out.println("Encoded password: " + encodedPassword);
        System.out.println("Verification: " + encoder.matches("testpassword", encodedPassword));
    }
}