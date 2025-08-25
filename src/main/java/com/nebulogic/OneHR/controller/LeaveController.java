package com.nebulogic.OneHR.controller;


import com.nebulogic.OneHR.dto.LeaveBalanceDto;
import com.nebulogic.OneHR.dto.LeaveRequest;
import com.nebulogic.OneHR.dto.LeaveResponse;
import com.nebulogic.OneHR.service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.xml.stream.events.Comment;
import java.util.HashMap;
import java.util.List;

@Controller
@RequestMapping("/api/v1/leaves")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    @PostMapping("/apply")
    public ResponseEntity<String> submitLeaveRequest(@RequestBody LeaveRequest leaveRequest) {
        try {
            leaveService.submitLeaveRequest(leaveRequest);
            return ResponseEntity.ok("Leave request submitted successfully.");
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/team/pending")
    public ResponseEntity<?> getTeamLeavesForManagerPendingApproval(@RequestParam Integer managerId) {
        try {
            List<LeaveResponse> subordinateLeaves = leaveService.getTeamLeavesForManagerPendingApproval(managerId);

            // Validation for an empty list
            if (subordinateLeaves.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body("No leave records found for the subordinates of this manager.");
            }

            // Return the list of leaves in the response
            return ResponseEntity.ok(subordinateLeaves);
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/approve")
    public ResponseEntity<?> approveLeave(@RequestParam Integer leaveId, @RequestParam Integer managerId, @RequestParam String Comment) {
        try {
            leaveService.approveLeave(leaveId, managerId, Comment);
            return ResponseEntity.ok("Leave request approved successfully.");
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/reject")
    public ResponseEntity<?> rejectLeave(@RequestParam Integer leaveId, @RequestParam Integer managerId, @RequestParam String Comment) {
        try {
            leaveService.rejectLeave(leaveId, managerId, Comment);
            return ResponseEntity.ok("Leave request approved successfully.");
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> userLeaveHistory(@RequestParam Integer userId) {
        try {
            List<LeaveResponse> userLeaves = leaveService.getUserLeaves(userId);

            if (userLeaves.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body("No leave records found for the subordinates of this manager.");
            }

            // Return the list of leaves in the response
            return ResponseEntity.ok(userLeaves);

        }catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    //Get Leave Balance of a User
    @GetMapping("/balance")
    public ResponseEntity<?> getUserLeaveBalance(@RequestParam Integer userId) {
        try {
            List<LeaveBalanceDto> userLeavesbal = leaveService.getLeaveBalance(userId);
            return ResponseEntity.ok(userLeavesbal);
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> HRseeall()
    {
        try{
            List<LeaveResponse> r = leaveService.HRgetAllLeaves();
            return ResponseEntity.ok(r);
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
