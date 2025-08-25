package com.nebulogic.OneHR.controller;

import com.nebulogic.OneHR.dto.AttendanceRecord;
import com.nebulogic.OneHR.dto.AttendanceUploadResponse;
import com.nebulogic.OneHR.Model.Attendance;
import com.nebulogic.OneHR.service.AttendanceUploadService;
import com.nebulogic.OneHR.util.JwtUtil;
import com.nebulogic.OneHR.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/attendance")
@CrossOrigin(origins = "*")
public class AttendanceController {
    
    @Autowired
    private AttendanceUploadService attendanceUploadService;
    
    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private JwtUtil jwtUtil;
    
    // Upload attendance Excel file for a specific user
    @PostMapping("/upload/{userId}")
    public ResponseEntity<AttendanceUploadResponse> uploadAttendanceFile(
            @PathVariable Integer userId,
            @RequestParam("file") MultipartFile file) {
        
        try {
            // Process the uploaded file
            AttendanceUploadService.AttendanceUploadResult result = 
                attendanceUploadService.processAttendanceFile(file, userId);
            
            // Create response
            AttendanceUploadResponse response = new AttendanceUploadResponse();
            response.setMessage("Attendance file uploaded successfully");
            response.setRecordsProcessed(result.getRecordsProcessed());
            response.setRecordsStored(result.getRecordsStored());
            response.setFileName(result.getFileName());
            response.setUserId(result.getUserId());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            // Handle validation errors
            AttendanceUploadResponse errorResponse = new AttendanceUploadResponse();
            errorResponse.setMessage("Upload failed: " + e.getMessage());
            errorResponse.setRecordsProcessed(0);
            errorResponse.setRecordsStored(0);
            errorResponse.setFileName(file.getOriginalFilename());
            errorResponse.setUserId(userId);
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            
        } catch (Exception e) {
            // Handle unexpected errors
            AttendanceUploadResponse errorResponse = new AttendanceUploadResponse();
            errorResponse.setMessage("Upload failed: " + e.getMessage());
            errorResponse.setRecordsProcessed(0);
            errorResponse.setRecordsStored(0);
            errorResponse.setFileName(file.getOriginalFilename());
            errorResponse.setUserId(userId);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // Get attendance history for logged-in user with optional filters
    @GetMapping("/my")
    public ResponseEntity<List<AttendanceRecord>> getMyAttendance(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer week,
            @RequestHeader("Authorization") String authHeader) {
        
        try {
            // Extract user ID from JWT token (you'll need to implement this)
            Integer userId = extractUserIdFromToken(authHeader);
            
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            List<Attendance> attendances;
            
            // Apply filters based on provided parameters
            if (year != null && month != null) {
                // Filter by year and month
                attendances = attendanceRepository.findByUserIdAndYearAndMonth(userId, year, month);
            } else if (year != null) {
                // Filter by year only
                attendances = attendanceRepository.findByUserIdAndYear(userId, year);
            } else {
                // No filters - get all attendance records
                attendances = attendanceRepository.findByUserIdOrderByAttendanceDateDesc(userId);
            }
            
            // Convert to DTOs
            List<AttendanceRecord> attendanceRecords = attendances.stream()
                    .map(this::convertToAttendanceRecord)
                    .collect(Collectors.toList());
            
            if (attendanceRecords.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            return ResponseEntity.ok(attendanceRecords);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Helper method to convert Attendance entity to AttendanceRecord DTO
    private AttendanceRecord convertToAttendanceRecord(Attendance attendance) {
        AttendanceRecord record = new AttendanceRecord();
        record.setId(attendance.getId());
        record.setUserId(attendance.getUser().getId());
        record.setUserName(attendance.getUser().getName());
        record.setAttendanceDate(attendance.getAttendanceDate());
        record.setCheckInTime(attendance.getCheckInTime());
        record.setCheckOutTime(attendance.getCheckOutTime());
        record.setTotalHoursWorked(attendance.getTotalHoursWorked());
        return record;
    }
    
    // Helper method to extract user ID from JWT token
    // Update the extractUserIdFromToken method:
private Integer extractUserIdFromToken(String authHeader) {
    try {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            // Validate token (without email for now)
            if (jwtUtil.validateToken(token)) {
                // Extract user ID from token
                Integer userId = jwtUtil.extractUserId(token);
                return userId;
            }
        }
        return null;
    } catch (Exception e) {
        return null;
    }
}
}