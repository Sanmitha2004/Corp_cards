package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class Receipt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long receiptId;

    @ManyToOne @JoinColumn(name = "txn_id")
    private CardTransaction transaction;

    private String fileUri;

    @Column(columnDefinition = "json")
    private String ocrJson;

    @ManyToOne @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    @CreationTimestamp
    private LocalDateTime uploadedDate;

    @Enumerated(EnumType.STRING)
    private Status status;
}