package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.AddProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

public interface ProjectService {

    ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO);

    List<ProjectResponseDTO> getAllProjects(ProjectStatus status);

    ProjectResponseDTO getProjectById(Long projectId);

    ProjectResponseDTO updateProjectStatus(Long projectId, ProjectStatus status);

    void deleteProject(Long projectId);

    ProjectMemberResponseDTO addMember(Long projectId, AddProjectMemberRequestDTO requestDTO);

    List<ProjectMemberResponseDTO> getProjectMembers(Long projectId);

    void removeMember(Long projectId, Long developerId);
}

