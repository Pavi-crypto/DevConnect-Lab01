package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** POST /api/v1/projects. The owner is referenced by ID only; project ID and createdAt are server-controlled. */
public record CreateProjectRequest(
        @NotBlank(message = "Title is required and must not be blank")
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        String title,

        @NotBlank(message = "Description is required and must not be blank")
        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        @NotNull(message = "ownerId is required")
        Long ownerId,

        List<@NotBlank @Size(max = 100) String> skills) {
}
