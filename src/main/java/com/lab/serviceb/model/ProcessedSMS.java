package com.lab.serviceb.model;

/*
    @project   service-b
    @class     ProcessedSMS
    @version   1.0.0
    @since     22.10.2025 - 23:55
*/

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "processed_sms")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedSMS {

    @Id
    private String id;

    @Column(nullable = false)
    private String sender;

    @Column(nullable = false)
    private String receiver;

    @Column(nullable = false, length = 500)
    private String text;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "run_id", nullable = false)
    private String runId;

    @Column(nullable = false)
    private String channel;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        if (processedAt == null) {
            processedAt = LocalDateTime.now();
        }
    }
}