package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;

/** Single project. The owner is a bounded summary (id + name), not an entity graph. */
public record ProjectResponse(
        Long id,
        String title,
        String description,
        String gitHubUrl,
        Long ownerId,
        String ownerName,
        List<String> skills,
        int memberCount,
        LocalDateTime createdAt) {

    public static ProjectResponse from(Project p) {
        return new ProjectResponse(p.getProjectId(), p.getProjectTitle(), p.getProjectDescription(),
                p.getGitHubUrl(), p.getProjectOwner().getId(), p.getProjectOwner().getName(),
                p.getSkills().stream().sorted().toList(),
                p.getMembers() == null ? 0 : p.getMembers().size(),
                p.getProjectCreatedAt());
    }
}
