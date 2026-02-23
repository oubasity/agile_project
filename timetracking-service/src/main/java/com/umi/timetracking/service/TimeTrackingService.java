package com.umi.timetracking.service;

import com.umi.timetracking.client.TaskClient;
import com.umi.timetracking.client.UserClient;
import com.umi.timetracking.config.RabbitMQConfig;
import com.umi.timetracking.dto.TaskDTO;
import com.umi.timetracking.dto.UserDTO;
import com.umi.timetracking.event.TimeLoggedEvent;
import com.umi.timetracking.model.TimeEntry;
import com.umi.timetracking.repository.TimeEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TimeTrackingService {

    private final TimeEntryRepository timeEntryRepository;
    private final TaskClient taskClient;
    private final UserClient userClient;
    private final RabbitTemplate rabbitTemplate;

    public List<TimeEntry> getAllTimeEntries() {
        return timeEntryRepository.findAll();
    }

    public Optional<TimeEntry> getTimeEntryById(Long id) {
        return timeEntryRepository.findById(id);
    }

    public List<TimeEntry> getTimeEntriesByTask(Long taskId) {
        return timeEntryRepository.findByTaskId(taskId);
    }

    public List<TimeEntry> getTimeEntriesByUser(Long userId) {
        return timeEntryRepository.findByUserId(userId);
    }

    public List<TimeEntry> getTimeEntriesByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return timeEntryRepository.findByUserIdAndDateBetween(userId, startDate, endDate);
    }

    @Transactional
    public TimeEntry createTimeEntry(TimeEntry timeEntry) {
        // Validation de la tâche
        try {
            TaskDTO task = taskClient.getTaskById(timeEntry.getTaskId());
            if (task == null) {
                throw new RuntimeException("Task not found");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error validating task: " + e.getMessage());
        }

        // Validation de l'utilisateur
        try {
            UserDTO user = userClient.getUserById(timeEntry.getUserId());
            if (user == null) {
                throw new RuntimeException("User not found");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error validating user: " + e.getMessage());
        }

        TimeEntry savedEntry = timeEntryRepository.save(timeEntry);

        // Publication de l'événement RabbitMQ
        try {
            TimeLoggedEvent event = TimeLoggedEvent.builder()
                    .timeEntryId(savedEntry.getId())
                    .taskId(savedEntry.getTaskId())
                    .userId(savedEntry.getUserId())
                    .hoursSpent(savedEntry.getHoursSpent())
                    .date(savedEntry.getDate())
                    .build();
            
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_AGILE, RabbitMQConfig.ROUTING_KEY_TIME_LOGGED, event);
        } catch (Exception e) {
            System.err.println("Failed to send RabbitMQ message: " + e.getMessage());
        }

        return savedEntry;
    }

    @Transactional
    public TimeEntry updateTimeEntry(Long id, TimeEntry timeEntryDetails) {
        TimeEntry timeEntry = timeEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Time entry not found"));

        timeEntry.setDate(timeEntryDetails.getDate());
        timeEntry.setHoursSpent(timeEntryDetails.getHoursSpent());
        timeEntry.setDescription(timeEntryDetails.getDescription());

        return timeEntryRepository.save(timeEntry);
    }

    @Transactional
    public void deleteTimeEntry(Long id) {
        timeEntryRepository.deleteById(id);
    }
}
