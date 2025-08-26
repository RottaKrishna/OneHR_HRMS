package com.nebulogic.OneHR.service;

import com.nebulogic.OneHR.Model.Attendance;
import com.nebulogic.OneHR.Model.User;
import com.nebulogic.OneHR.repository.AttendanceRepository;
import com.nebulogic.OneHR.repository.UserRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class AttendanceUploadService {
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Method to process Excel file and store attendance records
    @Transactional
    public AttendanceUploadResult processAttendanceFile(MultipartFile file, Integer userId) throws IOException {
        // Validate input parameters
        
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }
        
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        // Find user by ID
        User user = userRepository.findByEmployeeId(userId)
        .orElseThrow(() -> new IllegalArgumentException("User not found with Employee ID: " + userId));
        // Add debug logging
System.out.println("Found user: " + user.getName() + " with ID: " + user.getId() + " and Employee ID: " + user.getEmployeeId());
        // Validate file extension
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".xlsx")) {
            throw new IllegalArgumentException("Only .xlsx files are supported");
        }
        
        // Initialize counters
        int recordsProcessed = 0;
        int recordsStored = 0;
        List<String> errors = new ArrayList<>();
        
        // Process the Excel file
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0); // Get first sheet
            
            // Extract dates from first row (row index 0)
            List<LocalDate> dates = extractDatesFromFirstRow(sheet);
            
            // Extract days from second row (row index 1)
            List<String> days = extractDaysFromSecondRow(sheet);
            
            // Extract check-in times from fourth row (row index 3)
            List<String> checkInTimes = extractTimesFromRow(sheet, 3, "In_Time");
            
            // Extract check-out times from fifth row (row index 4)
            List<String> checkOutTimes = extractTimesFromRow(sheet, 4, "Out_Time");
            
            // Extract total working hours from sixth row (row index 5)
            List<String> totalHours = extractTimesFromRow(sheet, 5, "Total_WorkingHrs");
            
            // Process each day's data
            for (int i = 0; i < dates.size(); i++) {
                try {
                    LocalDate date = dates.get(i);
                    String day = days.get(i);
                    String checkInTimeStr = checkInTimes.get(i);
                    String checkOutTimeStr = checkOutTimes.get(i);
                    String totalHoursStr = totalHours.get(i);
                    
                    // Skip weekends (Saturday and Sunday)
                    if ("Sat".equalsIgnoreCase(day) || "Sun".equalsIgnoreCase(day)) {
                        continue;
                    }
                    
                    // Skip if no check-in time (empty cell)
                    if (checkInTimeStr == null || checkInTimeStr.trim().isEmpty()) {
                        continue;
                    }
                    
                    recordsProcessed++;
                    
                    // Create attendance record
                    Attendance attendance = createAttendanceRecord(
                            user, date, checkInTimeStr, checkOutTimeStr, totalHoursStr);
                    
                    // Save to database
                    attendanceRepository.save(attendance);
                    recordsStored++;
                    
                } catch (Exception e) {
                    errors.add("Error processing day " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
        
        // Return result
        return new AttendanceUploadResult(
                recordsProcessed,
                recordsStored,
                errors,
                fileName,
                userId
        );
    }
    
    // Extract dates from first row of Excel
    private List<LocalDate> extractDatesFromFirstRow(Sheet sheet) {
        List<LocalDate> dates = new ArrayList<>();
        Row firstRow = sheet.getRow(0);
        
        if (firstRow == null) {
            throw new IllegalArgumentException("First row is empty");
        }
        
        // Start from second cell (index 1) as first cell is empty
        for (int cellIndex = 1; cellIndex < firstRow.getLastCellNum(); cellIndex++) {
            Cell cell = firstRow.getCell(cellIndex);
            if (cell != null) {
                try {
                    // Get current year and month
                    int currentYear = LocalDate.now().getYear();
                    int currentMonth = LocalDate.now().getMonthValue();
                    
                    // Get day from cell
                    int day = (int) cell.getNumericCellValue();
                    
                    // Create LocalDate
                    LocalDate date = LocalDate.of(currentYear, currentMonth, day);
                    dates.add(date);
                } catch (Exception e) {
                    // Skip invalid date cells
                    continue;
                }
            }
        }
        
        return dates;
    }
    
    // Extract days from second row of Excel
    private List<String> extractDaysFromSecondRow(Sheet sheet) {
        List<String> days = new ArrayList<>();
        Row secondRow = sheet.getRow(1);
        
        if (secondRow == null) {
            throw new IllegalArgumentException("Second row is empty");
        }
        
        // Start from second cell (index 1) as first cell is empty
        for (int cellIndex = 1; cellIndex < secondRow.getLastCellNum(); cellIndex++) {
            Cell cell = secondRow.getCell(cellIndex);
            if (cell != null) {
                String day = cell.getStringCellValue();
                days.add(day);
            } else {
                days.add(""); // Empty string for empty cells
            }
        }
        
        return days;
    }
    
    // Extract times from specified row
private List<String> extractTimesFromRow(Sheet sheet, int rowIndex, String expectedHeader) {
    List<String> times = new ArrayList<>();
    Row row = sheet.getRow(rowIndex);
    
    if (row == null) {
        throw new IllegalArgumentException("Row " + rowIndex + " is empty");
    }
    
    // Validate header (first cell)
    Cell headerCell = row.getCell(0);
    if (headerCell == null || !expectedHeader.equals(headerCell.getStringCellValue())) {
        throw new IllegalArgumentException("Expected header '" + expectedHeader + "' not found in row " + rowIndex);
    }
    
    // Start from second cell (index 1) as first cell is header
    for (int cellIndex = 1; cellIndex < row.getLastCellNum(); cellIndex++) {
        Cell cell = row.getCell(cellIndex);
        if (cell != null) {
            String time = getCellValueAsString(cell);
            times.add(time);
        } else {
            times.add(""); // Empty string for empty cells
        }
    }
    
    return times;
}
private String getCellValueAsString(Cell cell) {
    if (cell == null) {
        return "";
    }
    
    switch (cell.getCellType()) {
        case STRING:
            return cell.getStringCellValue();
        case NUMERIC:
            // Check if it's a time value
        // Replace lines 217-225 with:
if (DateUtil.isCellDateFormatted(cell)) {
    // Convert time to string format HH:mm
    java.time.LocalTime time = cell.getLocalDateTimeCellValue().toLocalTime();
    return String.format("%d:%02d", time.getHour(), time.getMinute());
} else {
    // For regular numbers, convert to string
    double numericValue = cell.getNumericCellValue();
    return String.valueOf(numericValue);
}
        case BOOLEAN:
            return String.valueOf(cell.getBooleanCellValue());
        case FORMULA:
            return cell.getCellFormula();
        default:
            return "";
    }
}
    // Create attendance record from parsed data
    private Attendance createAttendanceRecord(User user, LocalDate date, String checkInTimeStr, 
                                            String checkOutTimeStr, String totalHoursStr) {
        Attendance attendance = new Attendance();
        attendance.setUser(user);
        attendance.setAttendanceDate(date);
        
        // Parse check-in time
        if (checkInTimeStr != null && !checkInTimeStr.trim().isEmpty()) {
            LocalTime checkInTime = parseTime(checkInTimeStr);
            attendance.setCheckInTime(checkInTime); 
        }
        
        // Parse check-out time
        if (checkOutTimeStr != null && !checkOutTimeStr.trim().isEmpty()) {
            LocalTime checkOutTime = parseTime(checkOutTimeStr);
            
            attendance.setCheckOutTime(checkOutTime);
        }
        
        // Parse total hours worked
        if (totalHoursStr != null && !totalHoursStr.trim().isEmpty()) {
            Double totalHours = parseTotalHours(totalHoursStr);
            attendance.setTotalHoursWorked(totalHours);
        }
        
        return attendance;
    }
    
    // Parse time string (HH:MM format) to LocalTime
    private LocalTime parseTime(String timeStr) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:mm");
            return LocalTime.parse(timeStr, formatter);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid time format: " + timeStr + ". Expected format: HH:MM");
        }
    }
    
    // Parse total hours string (HH:MM format) to Double
    private Double parseTotalHours(String hoursStr) {
        try {
            String[] parts = hoursStr.split(":");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid hours format: " + hoursStr);
            }
            
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            
            // Convert to decimal hours
            return hours + (minutes / 60.0);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid hours format: " + hoursStr + ". Expected format: HH:MM");
        }
    }
    
    // Inner class to hold upload result
    public static class AttendanceUploadResult {
        private final int recordsProcessed;
        private final int recordsStored;
        private final List<String> errors;
        private final String fileName;
        private final Integer userId;
        
        public AttendanceUploadResult(int recordsProcessed, int recordsStored, List<String> errors, 
                                    String fileName, Integer userId) {
            this.recordsProcessed = recordsProcessed;
            this.recordsStored = recordsStored;
            this.errors = errors;
            this.fileName = fileName;
            this.userId = userId;
        }
        
        // Getters
        public int getRecordsProcessed() { return recordsProcessed; }
        public int getRecordsStored() { return recordsStored; }
        public List<String> getErrors() { return errors; }
        public String getFileName() { return fileName; }
        public Integer getUserId() { return userId; }
    }
}