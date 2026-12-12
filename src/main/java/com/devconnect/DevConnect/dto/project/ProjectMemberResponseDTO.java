package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectMember;

import java.time.LocalDateTime;

public class ProjectMemberResponseDTO {

    private Long id;
    private Long projectId;
    private Long developerId;
    private String developerName;
    private MemberRole role;
    private LocalDateTime joinedAt;

    public static ProjectMemberResponseDTO from(ProjectMember member) {
        ProjectMemberResponseDTO dto = new ProjectMemberResponseDTO();
        dto.id = member.getId();
        dto.projectId = member.getProject().getProjectId();
        dto.developerId = member.getDeveloper().getDeveloperId();
        dto.developerName = member.getDeveloper().getName();
        dto.role = member.getMemberRole();
        dto.joinedAt = member.getJoinedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public MemberRole getRole() {
        return role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}

