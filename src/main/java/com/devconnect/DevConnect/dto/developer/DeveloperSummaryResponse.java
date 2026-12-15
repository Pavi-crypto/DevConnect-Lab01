package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

import java.util.List;

/** Bounded summary for list / search responses. */
public record DeveloperSummaryResponse(
        Long id,
        String name,
        String email,
        Double yearsOfExperience,
        List<String> skills) {

    public static DeveloperSummaryResponse from(Developer d) {
        return new DeveloperSummaryResponse(d.getId(), d.getName(), d.getEmail(),
                d.getYearsOfExperience(), DeveloperResponse.skillNames(d));
    }
}
