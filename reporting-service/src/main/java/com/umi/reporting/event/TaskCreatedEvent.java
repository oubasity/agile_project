package com.umi.reporting.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskCreatedEvent {
    private Long taskId;
    private Long projectId;
    private Long userId;
    private LocalDateTime createdAt;
}
