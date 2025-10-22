package com.lab.serviceb.controller;

/*
    @project   service-b
    @class     ResultController
    @version   1.0.0
    @since     22.10.2025 - 23:54
*/

import com.lab.serviceb.model.RunResult;
import com.lab.serviceb.repository.RunResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:8080"})
public class ResultController {

    private final RunResultRepository runResultRepository;

    @GetMapping
    public ResponseEntity<List<RunResult>> getAllResults() {
        log.info("Getting all results");
        List<RunResult> results = runResultRepository.findAllByOrderByStartedAtDesc();
        return ResponseEntity.ok(results);
    }

    @GetMapping("/{runId}")
    public ResponseEntity<RunResult> getResultByRunId(@PathVariable String runId) {
        log.info("Getting result for runId: {}", runId);
        return runResultRepository.findById(runId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}