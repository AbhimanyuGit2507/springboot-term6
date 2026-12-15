package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMemberRepository projectMemberRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.skillRepository = skillRepository;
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
        project.setSkills(resolveSkills(requestDTO.getSkills()));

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
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        existing.setTitle(requestDTO.getTitle());
        existing.setDescription(requestDTO.getDescription());
        existing.setStatus(requestDTO.getStatus());
        existing.setSkills(resolveSkills(requestDTO.getSkills()));

        return ProjectResponseDTO.from(projectRepository.save(existing));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Update payload must not be empty");
        }

        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (requestDTO.getTitle() != null) {
            existing.setTitle(requestDTO.getTitle());
        }
        if (requestDTO.getDescription() != null) {
            existing.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.getStatus() != null) {
            existing.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.getSkills() != null) {
            existing.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        return ProjectResponseDTO.from(projectRepository.save(existing));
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
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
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

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return List.of();
        }

        List<Skill> resolved = new ArrayList<>();
        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            String trimmed = rawName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
            if (!resolved.contains(skill)) {
                resolved.add(skill);
            }
        }
        return resolved;
    }
}
