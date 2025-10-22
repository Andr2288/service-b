package com.lab.serviceb.model;

/*
    @project   service-b
    @class     RunResult
    @version   1.0.0
    @since     22.10.2025 - 23:55
*/

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "run_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RunResult {

    @Id
    @Column(name = "run_id")
    private String runId;

    @Column(nullable = false)
    private String channel;

    @Column(nullable = false)
    private Integer total;

    @Column(nullable = false)
    private Integer processed;

    @Column(nullable = false)
    private Integer failed;

    @Column(name = "average_processing_ms")
    private Double averageProcessingMs;

    @Column(name = "total_time_ms")
    private Long totalTimeMs;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @Column(length = 500)
    private String notes;
}