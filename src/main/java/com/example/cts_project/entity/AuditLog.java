package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long auditId;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private String action;
    private String resource;
    @CreationTimestamp
    private LocalDateTime timestamp;
    @Column(columnDefinition = "json") private String metadata;
}