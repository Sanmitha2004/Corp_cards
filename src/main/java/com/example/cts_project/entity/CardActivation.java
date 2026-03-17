package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class CardActivation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long activationId;

    @ManyToOne @JoinColumn(name = "card_account_id")
    private CardAccount cardAccount;

    private String activationMethod; // Portal/IVR/API [cite: 135]

    @CreationTimestamp
    private LocalDateTime activationDate;

    @Enumerated(EnumType.STRING)
    private Status status;
}