package com.umi.timetracking.controller;

import com.umi.timetracking.model.TimeEntry;
import com.umi.timetracking.service.TimeTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/timetracking")
@RequiredArgsConstructor
public class TimeTrackingController {

    private final TimeTrackingService timeTrackingService;

    @GetMapping
    public ResponseEntity<List<TimeEntry>> getAllTimeEntries() {
        return ResponseEntity.ok(timeTrackingService.getAllTimeEntries());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TimeEntry> getTimeEntryById(@PathVariable Long id) {
        return timeTrackingService.getTimeEntryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<TimeEntry>> getTimeEntriesByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(timeTrackingService.getTimeEntriesByTask(taskId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TimeEntry>> getTimeEntriesByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(timeTrackingService.getTimeEntriesByUser(userId));
    }

    @GetMapping("/user/{userId}/range")
    public ResponseEntity<List<TimeEntry>> getTimeEntriesByUserAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(timeTrackingService.getTimeEntriesByUserAndDateRange(userId, startDate, endDate));
    }

    @PostMapping
    public ResponseEntity<TimeEntry> createTimeEntry(@RequestBody TimeEntry timeEntry) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(timeTrackingService.createTimeEntry(timeEntry));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<TimeEntry> updateTimeEntry(@PathVariable Long id, @RequestBody TimeEntry timeEntry) {
        try {
            return ResponseEntity.ok(timeTrackingService.updateTimeEntry(id, timeEntry));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimeEntry(@PathVariable Long id) {
        timeTrackingService.deleteTimeEntry(id);
        return ResponseEntity.noContent().build();
    }
}
