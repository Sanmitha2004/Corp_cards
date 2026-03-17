package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import java.time.LocalDate;

@Entity
@Data
public class ExpenseLine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long expenseLineId;

    @ManyToOne @JoinColumn(name = "txn_id")
    private CardTransaction transaction;

    @ManyToOne @JoinColumn(name = "user_id")
    private User user;

    private LocalDate expenseDate;
    private String category;
    private Double amount;
    private String currency;
    private Double taxAmount;
    private String costCenterCode;
    private String notes;

    @Enumerated(EnumType.STRING)
    private Status status;
}