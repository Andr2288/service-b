package com.lab.serviceb.dto;

/*
    @project   service-b
    @class     BatchRequest
    @version   1.0.0
    @since     22.10.2025 - 23:54
*/

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchRequest {
    private String runId;
    private String channel;
    private List<SMSRequest> messages;
}