package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * PATCH /api/v1/projects/{id} - PARTIAL update.
 *  - Omitted field: unchanged.
 *  - Explicit null: treated exactly like omitted (unchanged); PATCH cannot clear a field.
 *  - Supplied "skills" REPLACES the skill set ([] removes all).
 */
public record PatchProjectRequest(
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
        String title,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        @Pattern(regexp = ".*\\S.*", message = "Description must not be blank")
        String description,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        List<@NotBlank @Size(max = 100) String> skills) {
}
