package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;

@Entity
@Data
public class UserOrgRole {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long uorId;

    @ManyToOne @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne @JoinColumn(name = "org_id")
    private Organization organization;

    @ManyToOne @JoinColumn(name = "program_id")
    private Program program;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private Status status;
}