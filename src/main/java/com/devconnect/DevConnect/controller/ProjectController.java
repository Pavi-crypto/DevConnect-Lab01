package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectById(projectId));
    }

    /** GET /api/v1/projects/search?skill=java */
    @GetMapping("/search")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectBySkill(skill));
    }

    /** Projects owned by a developer (Project.projectOwner); 404 if the developer is unknown. */
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectByDeveloperId(@PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectByDeveloperId(developerId));
    }

    /** 201 + Location; 400 validation; 404 unknown owner; 409 duplicate title for the same owner. */
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) {
        ProjectResponse created = projectService.createProject(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(@PathVariable Long projectId,
                                                          @Valid @RequestBody ReplaceProjectRequest request) {
        return ResponseEntity.ok(projectService.replaceProject(projectId, request));
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long projectId,
                                                         @Valid @RequestBody PatchProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(projectId, request));
    }
}
