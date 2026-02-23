package com.umi.task.service;

import com.umi.task.client.ProjectClient;
import com.umi.task.client.UserClient;
import com.umi.task.config.RabbitMQConfig;
import com.umi.task.dto.ProjectDTO;
import com.umi.task.dto.UserDTO;
import com.umi.task.event.TaskCreatedEvent;
import com.umi.task.model.Task;
import com.umi.task.model.TaskStatus;
import com.umi.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectClient projectClient;
    private final UserClient userClient;
    private final RabbitTemplate rabbitTemplate;

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    public List<Task> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> getTasksBySprint(Long sprintId) {
        return taskRepository.findBySprintId(sprintId);
    }

    public List<Task> getTasksByAssignee(Long userId) {
        return taskRepository.findByAssignedUserId(userId);
    }

    @Transactional
    public Task createTask(Task task) {
        // Validation du projet
        if (task.getProjectId() != null) {
            try {
                ProjectDTO project = projectClient.getProjectById(task.getProjectId());
                if (project == null) {
                    throw new RuntimeException("Project not found");
                }
            } catch (Exception e) {
                throw new RuntimeException("Error validating project: " + e.getMessage());
            }
        }

        // Validation de l'assignation
        if (task.getAssignedUserId() != null) {
            validateUser(task.getAssignedUserId());
        }

        // Validation du créateur
        if (task.getCreatedByUserId() != null) {
            validateUser(task.getCreatedByUserId());
        }

        Task savedTask = taskRepository.save(task);

        // Publication de l'événement RabbitMQ
        try {
            TaskCreatedEvent event = TaskCreatedEvent.builder()
                    .taskId(savedTask.getId())
                    .projectId(savedTask.getProjectId())
                    .userId(savedTask.getCreatedByUserId())
                    .createdAt(LocalDateTime.now())
                    .build();
            
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_AGILE, RabbitMQConfig.ROUTING_KEY_TASK_CREATED, event);
        } catch (Exception e) {
            // On ne veut pas bloquer la création de la tâche si RabbitMQ est down
            System.err.println("Failed to send RabbitMQ message: " + e.getMessage());
        }

        return savedTask;
    }

    @Transactional
    public Task updateTask(Long id, Task taskDetails) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        task.setTitle(taskDetails.getTitle());
        task.setDescription(taskDetails.getDescription());
        task.setType(taskDetails.getType());
        task.setPriority(taskDetails.getPriority());
        task.setStatus(taskDetails.getStatus());
        task.setStoryPoints(taskDetails.getStoryPoints());
        
        // Si on change l'assignation, on valide le nouvel utilisateur
        if (taskDetails.getAssignedUserId() != null && !taskDetails.getAssignedUserId().equals(task.getAssignedUserId())) {
            validateUser(taskDetails.getAssignedUserId());
            task.setAssignedUserId(taskDetails.getAssignedUserId());
        }

        if (taskDetails.getSprintId() != null) {
            task.setSprintId(taskDetails.getSprintId());
        }

        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    private void validateUser(Long userId) {
        try {
            UserDTO user = userClient.getUserById(userId);
            if (user == null) {
                throw new RuntimeException("User not found with id: " + userId);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error communicating with User Service: " + e.getMessage());
        }
    }
}
