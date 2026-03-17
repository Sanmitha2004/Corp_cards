package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;

@Entity
@Data
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long deptId;

    @ManyToOne @JoinColumn(name = "org_id")
    private Organization organization;

    private String name;
    private String costCenterCode;

    @Enumerated(EnumType.STRING)
    private Status status;
}