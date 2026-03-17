package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class DisputeCase {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caseId;

    @ManyToOne @JoinColumn(name = "txn_id")
    private CardTransaction transaction;

    private String reasonCode;
    private String description;

    @CreationTimestamp
    private LocalDateTime openedDate;

    @Enumerated(EnumType.STRING)
    private Status status;
}