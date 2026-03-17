package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import java.time.LocalDateTime;

@Entity
@Data
public class CardTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long txnId;

    @ManyToOne @JoinColumn(name = "card_account_id")
    private CardAccount cardAccount;

    private LocalDateTime txnDate;
    private LocalDateTime postDate;
    private Double amount;
    private String currency;
    private String merchantName;
    private String merchantCountry;
    private String mcc;
    private String authCode;

    @Enumerated(EnumType.STRING)
    private Status status;
}