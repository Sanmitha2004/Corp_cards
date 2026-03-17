package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import java.time.LocalDate;

@Entity
@Data
public class CardAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cardAccountId;

    @ManyToOne @JoinColumn(name = "org_id")
    private Organization organization;

    @ManyToOne @JoinColumn(name = "program_id")
    private Program program;

    @Column(unique = true)
    private String cardRef; // MaskedPAN or TokenRef [cite: 124]

    @Enumerated(EnumType.STRING)
    private CardType cardType;

    @ManyToOne @JoinColumn(name = "holder_user_id")
    private User holder;

    private Double creditLimit;
    private Double availableLimit;

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDate openDate;
    private LocalDate closeDate;
}