package com.umi.reporting.service;

import com.umi.reporting.config.RabbitMQConfig;
import com.umi.reporting.event.TaskCreatedEvent;
import com.umi.reporting.event.TimeLoggedEvent;
import com.umi.reporting.model.ProjectStats;
import com.umi.reporting.repository.ProjectStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportingService {

    private final ProjectStatsRepository projectStatsRepository;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_REPORTING)
    @Transactional
    public void consumeTaskCreatedEvent(TaskCreatedEvent event) {
        if (event.getProjectId() != null) {
            ProjectStats stats = projectStatsRepository.findByProjectId(event.getProjectId())
                    .orElse(ProjectStats.builder()
                            .projectId(event.getProjectId())
                            .totalTasks(0)
                            .totalHoursSpent(0.0)
                            .build());
            
            stats.setTotalTasks(stats.getTotalTasks() + 1);
            projectStatsRepository.save(stats);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_REPORTING)
    @Transactional
    public void consumeTimeLoggedEvent(TimeLoggedEvent event) {
        // Note: Pour un vrai système, il faudrait récupérer le projectId via le taskId
        // Ici, on simplifie en supposant qu'on a un moyen de lier le temps au projet
        // Dans une implémentation complète, l'événement TimeLoggedEvent devrait contenir le projectId
        // ou on devrait appeler le TaskService pour l'obtenir.
    }

    public List<ProjectStats> getAllProjectStats() {
        return projectStatsRepository.findAll();
    }
}
