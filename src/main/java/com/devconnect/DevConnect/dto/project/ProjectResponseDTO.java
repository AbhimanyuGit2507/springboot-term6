package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;

public class ProjectResponseDTO {

    private Long id;
    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private String ownerName;
    private int memberCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.id = project.getProjectId();
        dto.title = project.getTitle();
        dto.description = project.getDescription();
        dto.status = project.getStatus();
        if (project.getOwner() != null) {
            dto.ownerId = project.getOwner().getDeveloperId();
            dto.ownerName = project.getOwner().getName();
        }
        dto.memberCount = project.getMembers() != null ? project.getMembers().size() : 0;
        dto.createdAt = project.getCreatedAt();
        dto.updatedAt = project.getUpdatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

