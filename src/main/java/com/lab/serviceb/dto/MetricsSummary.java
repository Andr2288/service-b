package com.lab.serviceb.dto;

/*
    @project   service-b
    @class     MetricsSummary
    @version   1.0.0
    @since     22.10.2025 - 23:55
*/

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetricsSummary {
    private String runId;
    private String channel;
    private Integer total;
    private Integer processed;
    private Integer failed;
    private Double averageProcessingMs;
    private Long totalTimeMs;
    private Boolean isCompleted;
}