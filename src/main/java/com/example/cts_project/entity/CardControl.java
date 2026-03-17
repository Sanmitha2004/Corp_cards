package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import java.time.LocalDateTime;

@Entity
@Data
public class CardControl {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long controlId;

    @ManyToOne @JoinColumn(name = "card_account_id")
    private CardAccount cardAccount;

    @Enumerated(EnumType.STRING)
    private ControlType controlType;

    @Column(columnDefinition = "json")
    private String valueJson;

    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;

    @Enumerated(EnumType.STRING)
    private Status status;
}