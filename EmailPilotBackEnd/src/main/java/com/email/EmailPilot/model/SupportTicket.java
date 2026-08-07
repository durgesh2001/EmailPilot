package com.email.EmailPilot.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_tickets")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String senderAddress;
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String bodyContent;

    private String sentimentStatus; // LLM output targets: POSITIVE, NEGATIVE, NEUTRAL
    private String priorityTier;     // LLM output targets: URGENT, NORMAL

    private String extractedPhone;
    private String extractedAltEmail;

    @Column(columnDefinition = "TEXT")
    private String keyRequirements;

    @Column(columnDefinition = "TEXT")
    private String aiGeneratedDraft;

    private boolean isResolved;
    private LocalDateTime receivedAt;

}
