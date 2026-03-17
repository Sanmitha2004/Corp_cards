package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
public class Statement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long statementId;

    @ManyToOne @JoinColumn(name = "card_account_id")
    private CardAccount cardAccount;

    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Double closingBalance;
    private Double minDue;

    @CreationTimestamp
    private LocalDateTime generatedDate;

    @Enumerated(EnumType.STRING)
    private Status status;
}