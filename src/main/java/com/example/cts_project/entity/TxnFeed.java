package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class TxnFeed {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long feedId;

    @ManyToOne @JoinColumn(name = "program_id")
    private Program program;

    private String source;

    @CreationTimestamp
    private LocalDateTime receivedDate;

    private Integer rowCount;

    @Enumerated(EnumType.STRING)
    private Status status;
}