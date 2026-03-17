package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;

@Entity
@Data
public class Program {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long programId;

    @ManyToOne @JoinColumn(name = "org_id")
    private Organization organization;

    private String programName;
    private String productType; // Corporate/PCard/T&E/Virtual [cite: 90]
    private String currency;

    @Enumerated(EnumType.STRING)
    private Status status;
}