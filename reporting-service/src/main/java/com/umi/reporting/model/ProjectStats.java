package com.umi.reporting.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "project_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long projectId;

    private Integer totalTasks;
    private Double totalHoursSpent;

    @PrePersist
    protected void onCreate() {
        if (totalTasks == null) totalTasks = 0;
        if (totalHoursSpent == null) totalHoursSpent = 0.0;
    }
}
