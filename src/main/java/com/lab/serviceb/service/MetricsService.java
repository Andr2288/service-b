package com.lab.serviceb.service;

/*
    @project   service-b
    @class     MetricsService
    @version   1.0.0
    @since     22.10.2025 - 23:56
*/

import com.lab.serviceb.dto.MetricsSummary;
import com.lab.serviceb.model.RunResult;
import com.lab.serviceb.repository.RunResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetricsService {

    private final MessageProcessor messageProcessor;
    private final RunResultRepository runResultRepository;

    public MetricsSummary getSummary(String runId) {
        // Перевіряємо, чи процес ще активний
        if (messageProcessor.isRunActive(runId)) {
            MessageProcessor.RunInfo runInfo = messageProcessor.getRunInfo(runId);

            MetricsSummary summary = new MetricsSummary();
            summary.setRunId(runId);
            summary.setChannel(runInfo.getChannel());
            summary.setTotal(runInfo.getTotal());
            summary.setProcessed(runInfo.getProcessed());
            summary.setFailed(runInfo.getFailed());
            summary.setAverageProcessingMs(runInfo.getAverageProcessingMs());
            summary.setTotalTimeMs(runInfo.getTotalTimeMs());
            summary.setIsCompleted(runInfo.isCompleted());

            // Якщо завершено - зберігаємо результат
            if (runInfo.isCompleted()) {
                messageProcessor.completeRun(runId);
            }

            return summary;
        }

        // Якщо процес завершено - витягуємо з БД
        return runResultRepository.findById(runId)
                .map(result -> {
                    MetricsSummary summary = new MetricsSummary();
                    summary.setRunId(result.getRunId());
                    summary.setChannel(result.getChannel());
                    summary.setTotal(result.getTotal());
                    summary.setProcessed(result.getProcessed());
                    summary.setFailed(result.getFailed());
                    summary.setAverageProcessingMs(result.getAverageProcessingMs());
                    summary.setTotalTimeMs(result.getTotalTimeMs());
                    summary.setIsCompleted(true);
                    return summary;
                })
                .orElse(null);
    }
}