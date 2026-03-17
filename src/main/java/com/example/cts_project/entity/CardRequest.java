package com.example.cts_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.example.cts_project.enums.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class CardRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @ManyToOne @JoinColumn(name = "org_id")
    private Organization organization;

    @ManyToOne @JoinColumn(name = "program_id")
    private Program program;

    @ManyToOne @JoinColumn(name = "requested_for_user_id")
    private User requestedFor;

    @Enumerated(EnumType.STRING)
    private CardType cardType;

    private String justification;
    private Double requestedLimit;

    @CreationTimestamp
    private LocalDateTime requestedDate;

    @Enumerated(EnumType.STRING)
    private Status status; // Submitted/Approved/Rejected/Issued [cite: 119]
}