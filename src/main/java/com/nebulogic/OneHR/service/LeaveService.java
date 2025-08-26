package com.nebulogic.OneHR.service;


import com.nebulogic.OneHR.Model.Leave;
import com.nebulogic.OneHR.Model.LeaveBalance;
import com.nebulogic.OneHR.Model.User;
import com.nebulogic.OneHR.dto.LeaveBalanceDto;
import com.nebulogic.OneHR.dto.LeaveRequest;
import com.nebulogic.OneHR.dto.LeaveResponse;
import com.nebulogic.OneHR.repository.LeaveBalanceRepository;
import com.nebulogic.OneHR.repository.LeaveRepository;
import com.nebulogic.OneHR.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.file.attribute.UserPrincipalNotFoundException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LeaveService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    LeaveBalanceRepository leaveBalanceRepository;


    public void submitLeaveRequest(LeaveRequest leaveRequest) {
        Optional<User> userOptional = userRepository.findById(leaveRequest.getUserId());
        if (userOptional.isEmpty() || !userOptional.get().isActive()) {
            throw new IllegalArgumentException("User not found or inactive.");
        }
        User user = userOptional.get();

        // Check for overlapping leave requests
        if (isOverlapping(user, leaveRequest)) {
            throw new IllegalStateException("Leave request overlaps with an existing leave.");
        }

        //Get the type of leave that the user wants to apply and check whether he has the remaining amt left
        LeaveBalance leaveBalance = user.getLeaveBalances().stream()
                .filter(lb -> lb.getLeaveType().equals(leaveRequest.getLeaveType()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Leave type not found for user."));

        int availableDays = leaveBalance.getAvailableDays(); // Assuming `getBalance()` gives the days count
        if (availableDays == 0 || leaveRequest.getNumberOfDays() > availableDays) {
            throw new IllegalStateException("No available days for leave type: " + leaveRequest.getLeaveType() + ".");
        }


        Leave leave = new Leave();
        leave.setUserId(user);
        leave.setLeaveStatus(Leave.LeaveStatus.Pending);
        leave.setLeaveType(leaveRequest.getLeaveType());
        leave.setFromDate(leaveRequest.getFromDate());
        leave.setToDate(leaveRequest.getToDate());
        leave.setReason(leaveRequest.getReason());
        leave.setAppliedAt(LocalDateTime.now());
        leave.setNumberOfDays(leaveRequest.getNumberOfDays());

        leaveRepository.save(leave);

    }


    public List<LeaveResponse> getTeamLeavesForManagerPendingApproval(Integer managerId)
    {
        // Step 1: Get the manager and their subordinates
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new IllegalArgumentException("Manager not found"));

        List<User> subordinates = manager.getSubordinates();

        // Step 2: Get All Pending leaves for each subordinate
        List<Leave> allLeaves = subordinates.stream()
                .flatMap(subordinate -> leaveRepository.findByUserId(subordinate).stream())
                .filter(leave -> leave.getLeaveStatus() == Leave.LeaveStatus.Pending)
                .toList();

        //Create A New Leave Response DTO
        List<LeaveResponse> subordinateleaves = new ArrayList<>();

        allLeaves.forEach(leave -> {
            LeaveResponse response = new LeaveResponse();

            // Populate the fields
            response.setLeaveId(leave.getId());
            response.setEmployeeName(leave.getUserId().getName()); // Assuming `User` has a `name` field
            response.setLeaveType(leave.getLeaveType().toString()); // Enum as String
            response.setFromDate(leave.getFromDate().toString()); // Format LocalDate as String
            response.setToDate(leave.getToDate().toString()); // Format LocalDate as String
            response.setReason(leave.getReason());
            response.setNumberOfDays(leave.getNumberOfDays());
            response.setAppliedOn(leave.getAppliedAt().toString());
            response.setLeaveStatus(leave.getLeaveStatus().toString());

            // Add to the response list
            subordinateleaves.add(response);
        });
        return subordinateleaves;
    }

    @Transactional
    public void approveLeave(Integer leaveId, Integer managerId, String comment) {
        // Validate if leaveId is null
        if (leaveId == null) {
            throw new IllegalArgumentException("Leave ID cannot be null.");
        }

        // Fetch the leave request by leaveId from the database
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("No leave request found with ID: %d", leaveId)));

        // Validate if the leave request is already approved
        if (leave.getLeaveStatus() != Leave.LeaveStatus.Pending) {
            throw new IllegalStateException(
                    String.format("Leave request with ID: %d is already approved or rejected.", leaveId));
        }

        // Approve the leave request
        leave.setLeaveStatus(Leave.LeaveStatus.Approved);
        leave.setReviewedAt(LocalDateTime.now());

        User approver = userRepository.findById(managerId)
                .orElseThrow(() -> new IllegalStateException(
                        "Manager with ID: %d not found. Please contact your administrator for assistance."));
        leave.setReviewedBy(approver);
        leave.setComment(comment);

        leaveRepository.save(leave);

        //Update the Employees Leave Balance for that Type of Leave
        User user = leave.getUserId();
        deductLeaveBalance(user, leave.getLeaveType(), leave.getNumberOfDays());
        //Need to write code to send notification to the user of the leave approval

    }

    public void rejectLeave(Integer leaveId, Integer managerId, String comment) {
        // Validate if leaveId is null
        if (leaveId == null) {
            throw new IllegalArgumentException("Leave ID cannot be null.");
        }

        // Fetch the leave request by leaveId from the database
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("No leave request found with ID: %d", leaveId)));

        // Validate if the leave request is already approved
        if (leave.getLeaveStatus() != Leave.LeaveStatus.Pending) {
            throw new IllegalStateException(
                    String.format("Leave request with ID: %d is already approved or rejected.", leaveId));
        }

        // Approve the leave request
        leave.setLeaveStatus(Leave.LeaveStatus.Rejected);
        leave.setReviewedAt(LocalDateTime.now());

        User approver = userRepository.findById(managerId)
                .orElseThrow(() -> new IllegalStateException(
                        "Manager with ID: %d not found. Please contact your administrator for assistance."));
        leave.setReviewedBy(approver);
        leave.setComment(comment);

        leaveRepository.save(leave);

        //Need to write code to send notification to the user of the leave rejection

    }

    public List<LeaveResponse> getUserLeaves(Integer userId)
    {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID provided.");
        }

        // Fetch the user from the database to ensure the user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + userId + " not found."));

        // Query leave requests of the user
        List<Leave> leaves = leaveRepository.findByUserId(user).stream().toList();

        List<LeaveResponse> userleaves = new ArrayList<>();

        //Map the leaves to Leave responses
        leaves.forEach(leave -> {
            LeaveResponse response = new LeaveResponse();

            // Populate the fields
            response.setLeaveId(leave.getId());
            response.setEmployeeName(leave.getUserId().getName()); // Assuming `User` has a `name` field
            response.setLeaveType(leave.getLeaveType().toString()); // Enum as String
            response.setFromDate(leave.getFromDate().toString()); // Format LocalDate as String
            response.setToDate(leave.getToDate().toString()); // Format LocalDate as String
            response.setReason(leave.getReason());
            response.setNumberOfDays(leave.getNumberOfDays());
            response.setLeaveStatus(leave.getLeaveStatus().toString());
            response.setComment(leave.getComment());
            response.setAppliedOn(leave.getAppliedAt().toString());
            response.setReviewedOn(leave.getReviewedAt() == null ? null : leave.getReviewedAt().toString());
            response.setReviewedBy(leave.getReviewedBy() == null ? null : leave.getReviewedBy().getName());

            // Add to the response list
            userleaves.add(response);
        });

        return userleaves;
    }


    public List<LeaveBalanceDto> getLeaveBalance(Integer userId) {
        // Validate if userId is null or invalid
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID provided.");
        }

        // Fetch the user from the database
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + userId + " not found."));

        // Retrieve the leave balances for the user
        List<LeaveBalance> leaveBalances = user.getLeaveBalances();

        // Map leave balances to LeaveBalanceDto
        return leaveBalances.stream().map(leaveBalance -> {
            LeaveBalanceDto dto = new LeaveBalanceDto();
            dto.setLeaveType(leaveBalance.getLeaveType());
            dto.setTotalnumberOfDays(leaveBalance.getTotalDays());
            dto.setRemainingNumberOfDays(leaveBalance.getAvailableDays());
            dto.setUsedNumberOfDays(leaveBalance.getTotalDays() - leaveBalance.getAvailableDays());
            return dto;
        }).collect(Collectors.toList());
    }



    //All Employees Leave History
    //For Now I will only send all the leaves
    public List<LeaveResponse> HRgetAllLeaves() {
        // Retrieve all leaves from the database
        List<Leave> allLeaves = leaveRepository.findAll();

        // Map each Leave entity to LeaveResponse DTO
        return allLeaves.stream().map(leave -> {
            LeaveResponse response = new LeaveResponse();
            response.setLeaveId(leave.getId());
            response.setEmployeeName(leave.getUserId().getName());
            response.setLeaveType(leave.getLeaveType().toString());
            response.setFromDate(leave.getFromDate().toString());
            response.setToDate(leave.getToDate().toString());
            response.setReason(leave.getReason());
            response.setNumberOfDays(leave.getNumberOfDays());
            response.setAppliedOn(leave.getAppliedAt().toString());
            response.setComment(leave.getComment());
            response.setLeaveStatus(leave.getLeaveStatus().toString());
            response.setReviewedOn(Optional.ofNullable(leave.getReviewedAt())
                    .map(LocalDateTime::toString)
                    .orElse(null));
            response.setReviewedBy(Optional.ofNullable(leave.getReviewedBy())
                    .map(User::getName)
                    .orElse(null));
            return response;
        }).collect(Collectors.toList());
    }


    //Helper Methods
    //-------------------------

    public boolean isOverlapping(User user, LeaveRequest leaveRequest) {
        return leaveRepository.existsByUserIdAndFromDateBetween(user, leaveRequest.getFromDate(), leaveRequest.getToDate()) ||
                leaveRepository.existsByUserIdAndToDateBetween(user, leaveRequest.getFromDate(), leaveRequest.getToDate());
    }


    public void deductLeaveBalance(User user, Leave.LeaveType leaveType, int daysToDeduct) {
        // Validate inputs
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (leaveType == null) {
            throw new IllegalArgumentException("Leave type cannot be null.");
        }
        if (daysToDeduct <= 0) {
            throw new IllegalArgumentException("Days to deduct must be greater than zero.");
        }

        // Find the leave balance entry for the specified leave type
        LeaveBalance leaveBalance = user.getLeaveBalances().stream()
                .filter(lb -> lb.getLeaveType() == leaveType)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No leave balance found for leave type: " + leaveType));

        // Check if the user has sufficient leave balance
        if (leaveBalance.getAvailableDays() < daysToDeduct) {
            throw new IllegalStateException("Insufficient leave balance for leave type: " + leaveType);
        }

        // Deduct the leave days from the available balance
        leaveBalance.setAvailableDays(leaveBalance.getAvailableDays() - daysToDeduct);
        leaveBalance.setUpdatedAt(LocalDateTime.now());

        // Save the updated leave balance
        leaveBalanceRepository.save(leaveBalance);
    }


}
