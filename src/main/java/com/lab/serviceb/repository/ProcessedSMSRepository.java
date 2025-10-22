package com.lab.serviceb.repository;

/*
    @project   service-b
    @class     ProcessedSMSRepository
    @version   1.0.0
    @since     22.10.2025 - 23:55
*/

import com.lab.serviceb.model.ProcessedSMS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessedSMSRepository extends JpaRepository<ProcessedSMS, String> {
    List<ProcessedSMS> findByRunId(String runId);
    long countByRunId(String runId);
}