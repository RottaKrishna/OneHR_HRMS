package com.nebulogic.OneHR.Model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(unique = true)
    private Integer employeeId;
    private String name;
    private String email;
    private String personalEmail;
    private String phone;

    //Only Date and no Time
    private LocalDate dob;
    //Only Date and no Time
    private LocalDate doj;
    //Only Date and no Time
    private LocalDate exitDate;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private Designation designation;

    @ManyToOne
    @JoinColumn(name="reporting_manager_id", referencedColumnName = "id", nullable = true)
    private User reportingManager;

    
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "team_id", referencedColumnName = "id", nullable = true)
    private Team team;

    public Boolean isActive;

    private Boolean isTeamLead;

    public boolean isActive() {
        return isActive;
    }

    //ENUMS Needed for this class
    //----------
    public enum Role{
        Employee,
        Manager,
        HR
    }

    //Related to the teams
    public enum Designation{
        @JsonProperty("Backend Developer")  //Client can send payload as "Backend Developer" and automatically deserializes to Backend_Developer
        Backend_Developer,
        @JsonProperty("Frontend Developer")
        Frontend_Developer,
        @JsonProperty("Business Analyst")
        Business_Analyst,
        @JsonProperty("Project Manager")
        Project_Manager,
        @JsonProperty("Human Resources")
        Human_Resources,
        @JsonProperty("Designer")
        Designer,
        @JsonProperty("DevOps")
        DevOps,
        @JsonProperty("QA")
        QA,
        @JsonProperty("RFP")
        RFP,
        CEO,
        CTO,
    }

    @JsonIgnore
    //Leave Balance Related Operations
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    //- **`cascade = CascadeType.ALL`**: Propagates all operations (persist, merge, remove, etc.) from `User` to associated instances. `LeaveBalance`
    private List<LeaveBalance> leaveBalances = new ArrayList<>();
    // Add this in User.java after the leaveBalances field
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Token> tokens = new ArrayList<>();
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Attendance> attendances = new ArrayList<>();
    @OneToMany(mappedBy = "reportingManager", cascade = CascadeType.ALL)
    private List<User> subordinates = new ArrayList<>();


}



/*
Sample Code to create a Leave balance in this case
* User user = new User();
user.setName("John Doe");

LeaveBalance sickLeave = new LeaveBalance();
sickLeave.setLeaveType(Leave.LeaveType.SICK);
sickLeave.setBalance(10);
sickLeave.setUser(user);

LeaveBalance casualLeave = new LeaveBalance();
casualLeave.setLeaveType(Leave.LeaveType.CASUAL);
casualLeave.setBalance(5);
casualLeave.setUser(user);

user.setLeaveBalances(List.of(sickLeave, casualLeave));

userRepository.save(user); // Will save user and leave balances

*
*
*
* */
