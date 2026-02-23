package com.umi.reporting.controller;

import com.umi.reporting.model.ProjectStats;
import com.umi.reporting.service.ReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reporting")
@RequiredArgsConstructor
public class ReportingController {

    private final ReportingService reportingService;

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectStats>> getProjectStats() {
        return ResponseEntity.ok(reportingService.getAllProjectStats());
    }
}
