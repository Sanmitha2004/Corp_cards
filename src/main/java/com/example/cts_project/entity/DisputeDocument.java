package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class DisputeDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long disputeDocId;

    @ManyToOne @JoinColumn(name = "case_id")
    private DisputeCase disputeCase;

    private String docType; // Receipt/Invoice/Proof/Letter [cite: 272]
    private String fileUri;

    @CreationTimestamp
    private LocalDateTime uploadedDate;
}