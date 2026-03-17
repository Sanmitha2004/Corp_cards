package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;

@Entity
@Data
public class MCCRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mccRuleId;

    @ManyToOne @JoinColumn(name = "program_id")
    private Program program;

    private String mcc;
    private String action; // Allow/Block/Flag [cite: 154]
    private String notes;

    @Enumerated(EnumType.STRING)
    private Status status;
}