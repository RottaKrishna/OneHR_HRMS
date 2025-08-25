package com.nebulogic.OneHR.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    public void sendPasswordResetEmail(String to, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        
        // Set email details
        message.setFrom("krishna.rotta@nebulogic.com"); // We'll configure this later
        message.setTo(to);
        message.setSubject("Password Reset Request - OneHR");
        
        // Email content
        String emailContent = """
            Hello,
            
            You requested a password reset for your OneHR account.
            
            Click the link below to reset your password:
            %s
            
            This link will expire in 24 hours.
            
            If you didn't request this, please ignore this email.
            
            Best regards,
            OneHR Team
            """.formatted(resetLink);
        
        message.setText(emailContent);
        
        // Send email
        mailSender.send(message);
        
        System.out.println("Password reset email sent to: " + to);
        System.out.println("Reset link: " + resetLink);
    }
    public void sendOnboardingEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        
        message.setFrom("krishna.rotta@nebulogic.com"); // Use your actual email
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        
        mailSender.send(message);
        
        System.out.println("Onboarding email sent to: " + to);
        System.out.println("Subject: " + subject);
    }
    
    public void sendWelcomeEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        
        message.setFrom("krishna.rotta@nebulogic.com"); // Use your actual email
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        
        mailSender.send(message);
        
        System.out.println("Welcome email sent to: " + to);
        System.out.println("Subject: " + subject);
    }
}