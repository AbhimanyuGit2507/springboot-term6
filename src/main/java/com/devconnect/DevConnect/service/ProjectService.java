package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

public interface ProjectService {

    ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO);

    List<ProjectResponseDTO> getAllProjects(ProjectStatus status);

    ProjectResponseDTO getProjectById(Long projectId);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO);

    ProjectResponseDTO updateProjectStatus(Long projectId, ProjectStatus status);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    void deleteProject(Long projectId);

    ProjectMemberResponseDTO addMember(Long projectId, AddProjectMemberRequestDTO requestDTO);

    List<ProjectMemberResponseDTO> getProjectMembers(Long projectId);

    void removeMember(Long projectId, Long developerId);
}
