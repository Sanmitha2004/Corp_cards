package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

@Entity
@Data
@Table(name = "Organization")
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orgId;

    @Column(unique = true)
    private String legalName;

    private String taxId;

    @Column(columnDefinition = "json")
    private String addressJson;

    @Enumerated(EnumType.STRING)
    private Status status;
}