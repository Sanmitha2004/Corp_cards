package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
public class ProgramStatement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long progStmtId;

    @ManyToOne @JoinColumn(name = "program_id")
    private Program program;

    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Double totalDue;

    @CreationTimestamp
    private LocalDateTime generatedDate;

    @Enumerated(EnumType.STRING)
    private Status status;
}