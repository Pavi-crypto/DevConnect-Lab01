package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * PATCH /api/v1/developers/{id} - PARTIAL update.
 *  - Omitted field: unchanged.
 *  - Explicit null: treated exactly like omitted (unchanged); PATCH cannot clear a field - use PUT for that.
 *  - Supplied "skills" REPLACES the skill set ([] removes all).
 */
public record PatchDeveloperRequest(
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
        String name,

        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Pattern(regexp = "^\\+[1-9]\\d{0,2}-\\d{5,16}$",
                message = "Phone number must follow +<Country Code>-<PhoneNumber> format (e.g., +91-9876543210)")
        String phoneNumber,

        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        @Pattern(regexp = ".*\\S.*", message = "Bio must not be blank")
        String bio,

        @PositiveOrZero(message = "Years of experience cannot be negative")
        @Max(value = 60, message = "Years of experience cannot exceed 60")
        Integer yearsOfExperience,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String githubUrl,

        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        String linkedInUrl,

        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        List<@NotBlank @Size(max = 100) String> skills) {
}
