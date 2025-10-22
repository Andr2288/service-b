package com.lab.serviceb.repository;

/*
    @project   service-b
    @class     RunResultRepository
    @version   1.0.0
    @since     22.10.2025 - 23:56
*/

import com.lab.serviceb.model.RunResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RunResultRepository extends JpaRepository<RunResult, String> {
    List<RunResult> findAllByOrderByStartedAtDesc();
}