package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;

import java.util.List;

public interface DeveloperService {

    /** Retrieves all developer profiles (summaries). */
    List<DeveloperSummaryResponse> getAllDevelopers();

    /** Retrieves one developer; throws ResourceNotFoundException (404) if unknown. */
    DeveloperResponse getDeveloperById(Long id);

    /** Search developers by skill (case-insensitive). */
    List<DeveloperSummaryResponse> getDeveloperBySkill(String skill);

    /** Creates a developer; throws DuplicateResourceException (409) on duplicate email/phone. */
    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    /** Full replacement (PUT). */
    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request);

    /** Partial update (PATCH): null fields are left unchanged. */
    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);
}
