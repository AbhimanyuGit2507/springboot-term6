package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.AddProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMemberRepository projectMemberRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = developerRepository.findById(requestDTO.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner developer not found with id: " + requestDTO.getOwnerId()));

        Project project = new Project();
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);

        Project savedProject = projectRepository.save(project);

        ProjectMember ownerMembership = new ProjectMember();
        ownerMembership.setProject(savedProject);
        ownerMembership.setDeveloper(owner);
        ownerMembership.setMemberRole(MemberRole.OWNER);
        projectMemberRepository.save(ownerMembership);
        savedProject.getMembers().add(ownerMembership);

        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects(ProjectStatus status) {
        List<Project> projects = status != null
                ? projectRepository.findByStatus(status)
                : projectRepository.findAll();

        return projects.stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProjectStatus(Long projectId, ProjectStatus status) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        project.setStatus(status);
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public void deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        projectRepository.deleteById(projectId);
    }

    @Override
    @Transactional
    public ProjectMemberResponseDTO addMember(Long projectId, AddProjectMemberRequestDTO requestDTO) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        Developer developer = developerRepository.findById(requestDTO.getDeveloperId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + requestDTO.getDeveloperId()));

        if (projectMemberRepository.existsByProjectProjectIdAndDeveloperDeveloperId(projectId, requestDTO.getDeveloperId())) {
            throw new DuplicateResourceException("Developer is already a member of this project");
        }

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setDeveloper(developer);
        member.setMemberRole(requestDTO.getRole() != null ? requestDTO.getRole() : MemberRole.CONTRIBUTOR);

        return ProjectMemberResponseDTO.from(projectMemberRepository.save(member));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectMemberResponseDTO> getProjectMembers(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        return projectMemberRepository.findByProjectProjectId(projectId)
                .stream()
                .map(ProjectMemberResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public void removeMember(Long projectId, Long developerId) {
        ProjectMember member = projectMemberRepository
                .findByProjectProjectIdAndDeveloperDeveloperId(projectId, developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Membership not found for project " + projectId + " and developer " + developerId));
        projectMemberRepository.delete(member);
    }
}

