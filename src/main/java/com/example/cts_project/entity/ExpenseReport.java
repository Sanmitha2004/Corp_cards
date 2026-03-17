package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
public class ExpenseReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    @ManyToOne @JoinColumn(name = "user_id")
    private User user;

    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Double totalAmount;
    private LocalDateTime submittedDate;

    @Enumerated(EnumType.STRING)
    private Status status;
}