package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import java.time.LocalDateTime;

@Entity
@Data
public class ApprovalStep {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long stepId;

    @ManyToOne @JoinColumn(name = "report_id")
    private ExpenseReport expenseReport;

    @ManyToOne @JoinColumn(name = "approver_user_id")
    private User approver;

    private String decision; // Pending/Approved/Rejected [cite: 218]
    private LocalDateTime decisionDate;
    private String remarks;
}