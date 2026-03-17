package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class ExportRef {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long exportId;

    @ManyToOne @JoinColumn(name = "report_id")
    private ExpenseReport expenseReport;

    private String exportType; // ERP/GL/Tax [cite: 253]
    private String payloadUri;

    @CreationTimestamp
    private LocalDateTime exportDate;

    @Enumerated(EnumType.STRING)
    private Status status;
}