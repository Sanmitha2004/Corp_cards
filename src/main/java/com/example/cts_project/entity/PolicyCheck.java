package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class PolicyCheck {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyCheckId;

    @ManyToOne @JoinColumn(name = "report_id")
    private ExpenseReport expenseReport;

    private String ruleName;
    private String result; // Pass/Fail [cite: 225]
    private String details;

    @CreationTimestamp
    private LocalDateTime checkedDate;
}