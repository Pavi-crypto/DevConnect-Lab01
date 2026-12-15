package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;

import java.util.List;

public interface ProjectService {

    List<ProjectSummaryResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectSummaryResponse> getProjectBySkill(String skill);

    /** Projects owned by the developer; 404 if the developer does not exist. */
    List<ProjectSummaryResponse> getProjectByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}
