package com.umi.timetracking.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeLoggedEvent {
    private Long timeEntryId;
    private Long taskId;
    private Long userId;
    private Double hoursSpent;
    private LocalDate date;
}
