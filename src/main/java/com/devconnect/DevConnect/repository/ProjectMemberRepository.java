package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    List<ProjectMember> findByProjectProjectId(Long projectId);

    Optional<ProjectMember> findByProjectProjectIdAndDeveloperDeveloperId(Long projectId, Long developerId);

    boolean existsByProjectProjectIdAndDeveloperDeveloperId(Long projectId, Long developerId);
}

