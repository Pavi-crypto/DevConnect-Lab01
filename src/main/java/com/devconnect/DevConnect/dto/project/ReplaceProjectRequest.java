package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * PUT /api/v1/projects/{id} - FULL replacement. title and description are required;
 * omitted gitHubUrl/skills are cleared. The owner cannot be changed through this contract.
 */
public record ReplaceProjectRequest(
        @NotBlank(message = "Title is required and must not be blank")
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        String title,

        @NotBlank(message = "Description is required and must not be blank")
        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        List<@NotBlank @Size(max = 100) String> skills) {
}
