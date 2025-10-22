package com.lab.serviceb.service;

/*
    @project   service-b
    @class     MessageProcessor
    @version   1.0.0
    @since     22.10.2025 - 23:56
*/

import com.lab.serviceb.dto.BatchRequest;
import com.lab.serviceb.dto.SMSRequest;
import com.lab.serviceb.model.ProcessedSMS;
import com.lab.serviceb.model.RunResult;
import com.lab.serviceb.repository.ProcessedSMSRepository;
import com.lab.serviceb.repository.RunResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProcessor {

    private final ProcessedSMSRepository processedSMSRepository;
    private final RunResultRepository runResultRepository;

    // Зберігаємо інформацію про запущені процеси
    private final Map<String, RunInfo> runInfoMap = new ConcurrentHashMap<>();

    @Transactional
    public void processBatch(BatchRequest batchRequest) {
        String runId = batchRequest.getRunId();
        String channel = batchRequest.getChannel();
        List<SMSRequest> messages = batchRequest.getMessages();

        log.info("Processing batch for runId: {}, channel: {}, count: {}",
                runId, channel, messages.size());

        // Ініціалізуємо runInfo, якщо ще не існує
        runInfoMap.putIfAbsent(runId, new RunInfo(runId, channel));
        RunInfo runInfo = runInfoMap.get(runId);

        long startTime = System.currentTimeMillis();
        int successCount = 0;
        int failedCount = 0;
        List<Long> processingTimes = new ArrayList<>();

        for (SMSRequest smsRequest : messages) {
            try {
                long messageStartTime = System.currentTimeMillis();

                // Обробка повідомлення
                ProcessedSMS processedSMS = new ProcessedSMS();
                processedSMS.setSender(smsRequest.getSender());
                processedSMS.setReceiver(smsRequest.getReceiver());
                processedSMS.setText(smsRequest.getText());
                processedSMS.setCreatedAt(LocalDateTime.now());
                processedSMS.setRunId(runId);
                processedSMS.setChannel(channel);

                processedSMSRepository.save(processedSMS);

                long messageEndTime = System.currentTimeMillis();
                processingTimes.add(messageEndTime - messageStartTime);

                successCount++;
                runInfo.incrementProcessed();

            } catch (Exception e) {
                log.error("Error processing message: {}", e.getMessage());
                failedCount++;
                runInfo.incrementFailed();
            }
        }

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        // Оновлюємо загальну статистику
        runInfo.addTotal(messages.size());
        runInfo.addProcessingTimes(processingTimes);
        runInfo.addTotalTime(totalTime);

        log.info("Batch processed: runId={}, success={}, failed={}, time={}ms",
                runId, successCount, failedCount, totalTime);
    }

    public void completeRun(String runId) {
        RunInfo runInfo = runInfoMap.get(runId);
        if (runInfo == null) {
            log.warn("RunInfo not found for runId: {}", runId);
            return;
        }

        // Створюємо фінальний результат
        RunResult result = new RunResult();
        result.setRunId(runId);
        result.setChannel(runInfo.getChannel());
        result.setTotal(runInfo.getTotal());
        result.setProcessed(runInfo.getProcessed());
        result.setFailed(runInfo.getFailed());
        result.setAverageProcessingMs(runInfo.getAverageProcessingMs());
        result.setTotalTimeMs(runInfo.getTotalTimeMs());
        result.setStartedAt(runInfo.getStartedAt());
        result.setFinishedAt(LocalDateTime.now());
        result.setNotes("Completed successfully");

        runResultRepository.save(result);
        runInfoMap.remove(runId);

        log.info("Run completed and saved: {}", runId);
    }

    public RunInfo getRunInfo(String runId) {
        return runInfoMap.get(runId);
    }

    public boolean isRunActive(String runId) {
        return runInfoMap.containsKey(runId);
    }

    // Внутрішній клас для збереження інформації про процес
    @lombok.Data
    public static class RunInfo {
        private final String runId;
        private final String channel;
        private final LocalDateTime startedAt;
        private int total = 0;
        private int processed = 0;
        private int failed = 0;
        private long totalTimeMs = 0;
        private final List<Long> processingTimes = new ArrayList<>();

        public RunInfo(String runId, String channel) {
            this.runId = runId;
            this.channel = channel;
            this.startedAt = LocalDateTime.now();
        }

        public synchronized void addTotal(int count) {
            this.total += count;
        }

        public synchronized void incrementProcessed() {
            this.processed++;
        }

        public synchronized void incrementFailed() {
            this.failed++;
        }

        public synchronized void addProcessingTimes(List<Long> times) {
            this.processingTimes.addAll(times);
        }

        public synchronized void addTotalTime(long time) {
            this.totalTimeMs += time;
        }

        public double getAverageProcessingMs() {
            if (processingTimes.isEmpty()) {
                return 0.0;
            }
            return processingTimes.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0.0);
        }

        public boolean isCompleted() {
            return total > 0 && (processed + failed) >= total;
        }
    }
}