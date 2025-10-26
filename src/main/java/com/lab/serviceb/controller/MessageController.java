    package com.lab.serviceb.controller;

/*
    @project   service-b
    @class     MessageController
    @version   1.0.0
    @since     22.10.2025 - 23:54
*/

    import com.lab.serviceb.dto.BatchRequest;
    import com.lab.serviceb.dto.MetricsSummary;
    import com.lab.serviceb.service.MessageProcessor;
    import com.lab.serviceb.service.MetricsService;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    import java.util.HashMap;
    import java.util.Map;

    @RestController
    @RequestMapping("/api")
    @RequiredArgsConstructor
    @Slf4j
    @CrossOrigin(origins = {"http://localhost:5173", "http://localhost:8080"})
    public class MessageController {

        private final MessageProcessor messageProcessor;
        private final MetricsService metricsService;

        @PostMapping("/messages/batch")
        public ResponseEntity<Map<String, String>> receiveBatch(@RequestBody BatchRequest batchRequest) {
            log.info("Received batch: runId={}, channel={}, count={}",
                    batchRequest.getRunId(),
                    batchRequest.getChannel(),
                    batchRequest.getMessages().size());

            try {
                messageProcessor.processBatch(batchRequest);

                Map<String, String> response = new HashMap<>();
                response.put("status", "success");
                response.put("runId", batchRequest.getRunId());
                response.put("channel", batchRequest.getChannel());
                response.put("message", "Batch received and processing");

                return ResponseEntity.ok(response);
            } catch (Exception e) {
                log.error("Error processing batch: {}", e.getMessage(), e);

                Map<String, String> response = new HashMap<>();
                response.put("status", "error");
                response.put("message", e.getMessage());

                return ResponseEntity.internalServerError().body(response);
            }
        }

        @GetMapping("/metrics/summary")
        public ResponseEntity<MetricsSummary> getMetricsSummary(@RequestParam String runId) {
            log.info("Getting metrics for runId: {}", runId);

            try {
                MetricsSummary summary = metricsService.getSummary(runId);

                if (summary == null) {
                    log.warn("No metrics found for runId: {}", runId);
                    summary = new MetricsSummary();
                    summary.setRunId(runId);
                    summary.setChannel("UNKNOWN");
                    summary.setTotal(0);
                    summary.setProcessed(0);
                    summary.setFailed(0);
                    summary.setAverageProcessingMs(0.0);
                    summary.setTotalTimeMs(0L);
                    summary.setIsCompleted(false);
                }

                return ResponseEntity.ok(summary);
            } catch (Exception e) {
                log.error("Error getting metrics for runId {}: {}", runId, e.getMessage(), e);

                MetricsSummary errorSummary = new MetricsSummary();
                errorSummary.setRunId(runId);
                errorSummary.setChannel("ERROR");
                errorSummary.setTotal(0);
                errorSummary.setProcessed(0);
                errorSummary.setFailed(0);
                errorSummary.setAverageProcessingMs(0.0);
                errorSummary.setTotalTimeMs(0L);
                errorSummary.setIsCompleted(false);

                return ResponseEntity.ok(errorSummary);
            }
        }
    }