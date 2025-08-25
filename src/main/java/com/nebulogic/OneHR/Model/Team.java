package com.nebulogic.OneHR.Model;


import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "teams")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Team {
    @Id
    private Integer id;

    private String name;


    @OneToOne
    @JoinColumn(name = "team_lead_id", referencedColumnName = "id", nullable = true)
    private User teamLead; 
    // Linked to User entity
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL)
    private List<User> teamMembers = new ArrayList<>();
}
