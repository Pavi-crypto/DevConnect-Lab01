package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

import java.time.LocalDateTime;
import java.util.List;

/** Response for a single developer. IDs and timestamps are server-controlled; skills are names only. */
public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        Double yearsOfExperience,
        String githubUrl,
        String linkedInUrl,
        List<String> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static DeveloperResponse from(Developer d) {
        return new DeveloperResponse(d.getId(), d.getName(), d.getEmail(), d.getPhoneNumber(), d.getBio(),
                d.getCity(), d.getYearsOfExperience(), d.getGithubInURL(), d.getLinkedInURL(),
                skillNames(d), d.getCreatedAt(), d.getUpdatedAt());
    }

    static List<String> skillNames(Developer d) {
        return d.getSkills() == null ? List.of()
                : d.getSkills().stream().map(s -> s.getName()).sorted().toList();
    }
}
