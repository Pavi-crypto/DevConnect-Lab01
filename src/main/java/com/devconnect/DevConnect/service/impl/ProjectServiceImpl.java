package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectSummaryResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return ProjectResponse.from(findOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(ProjectSummaryResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id " + developerId);
        }
        return projectRepository.findByProjectOwner_Id(developerId).stream()
                .map(ProjectSummaryResponse::from).toList();
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = developerRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner (developer) not found with id " + request.ownerId()));
        assertTitleFree(owner.getId(), request.title(), null);

        Project project = new Project();
        project.setProjectTitle(request.title());
        project.setProjectDescription(request.description());
        project.setGitHubUrl(request.gitHubUrl());
        project.setProjectOwner(owner);
        project.setSkills(skillResolver.cleanNames(request.skills()));

        return ProjectResponse.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project project = findOrThrow(projectId);
        assertTitleFree(project.getProjectOwner().getId(), request.title(), projectId);

        // PUT = full replacement: omitted optional fields are cleared. Owner is immutable here.
        project.setProjectTitle(request.title());
        project.setProjectDescription(request.description());
        project.setGitHubUrl(request.gitHubUrl());
        project.setSkills(skillResolver.cleanNames(request.skills()));

        return ProjectResponse.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = findOrThrow(projectId);
        if (request.title() != null) {
            assertTitleFree(project.getProjectOwner().getId(), request.title(), projectId);
            project.setProjectTitle(request.title());
        }
        // PATCH: null (omitted or explicit) = unchanged.
        if (request.description() != null) project.setProjectDescription(request.description());
        if (request.gitHubUrl() != null) project.setGitHubUrl(request.gitHubUrl());
        if (request.skills() != null) project.setSkills(skillResolver.cleanNames(request.skills()));

        return ProjectResponse.from(projectRepository.saveAndFlush(project));
    }

    private Project findOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + projectId));
    }

    /** One owner cannot have two projects with the same title (case-insensitive). */
    private void assertTitleFree(Long ownerId, String title, Long selfId) {
        projectRepository.findByProjectOwner_IdAndProjectTitleIgnoreCase(ownerId, title)
                .filter(p -> !p.getProjectId().equals(selfId))
                .ifPresent(p -> {
                    throw new DuplicateResourceException("This developer already has a project titled '" + title + "'");
                });
    }
}
