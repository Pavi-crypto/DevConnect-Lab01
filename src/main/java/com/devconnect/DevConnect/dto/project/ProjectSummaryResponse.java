package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;

import java.util.List;

/** Compact project for list / search / by-developer responses. */
public record ProjectSummaryResponse(
        Long id,
        String title,
        Long ownerId,
        List<String> skills) {

    public static ProjectSummaryResponse from(Project p) {
        return new ProjectSummaryResponse(p.getProjectId(), p.getProjectTitle(),
                p.getProjectOwner().getId(), p.getSkills().stream().sorted().toList());
    }
}
