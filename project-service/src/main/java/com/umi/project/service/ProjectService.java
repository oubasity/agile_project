package com.umi.project.service;

import com.umi.project.client.UserClient;
import com.umi.project.dto.UserDTO;
import com.umi.project.model.Project;
import com.umi.project.model.Sprint;
import com.umi.project.repository.ProjectRepository;
import com.umi.project.repository.SprintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final UserClient userClient;

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    @Transactional
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    @Transactional
    public Project addMemberToProject(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // Vérification de l'existence de l'utilisateur via Feign
        try {
            UserDTO user = userClient.getUserById(userId);
            if (user == null) {
                throw new RuntimeException("User not found in User Service");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error communicating with User Service: " + e.getMessage());
        }

        project.getMemberIds().add(userId);
        return projectRepository.save(project);
    }

    @Transactional
    public Sprint createSprint(Long projectId, Sprint sprint) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        sprint.setProject(project);
        return sprintRepository.save(sprint);
    }

    public List<Sprint> getSprintsByProject(Long projectId) {
        return sprintRepository.findByProjectId(projectId);
    }
}
