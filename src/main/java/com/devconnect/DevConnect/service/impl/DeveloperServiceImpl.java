package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperSummaryResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return DeveloperResponse.from(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(DeveloperSummaryResponse::from).toList();
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        assertUnique(request.getEmail(), request.getPhoneNumber(), null);

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setCity(request.getCity());
        developer.setSkills(skillResolver.resolve(request.getSkills()));

        return DeveloperResponse.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer developer = findOrThrow(id);
        assertUnique(request.email(), request.phoneNumber(), id);

        // PUT = full replacement: omitted optional fields are cleared.
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setYearsOfExperience(request.yearsOfExperience().doubleValue());
        developer.setGithubInURL(request.githubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setCity(request.city());
        developer.setSkills(skillResolver.resolve(request.skills()));

        return DeveloperResponse.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = findOrThrow(id);
        assertUnique(request.email(), request.phoneNumber(), id);

        // PATCH: null (omitted or explicit) = unchanged.
        if (request.name() != null) developer.setName(request.name());
        if (request.email() != null) developer.setEmail(request.email());
        if (request.phoneNumber() != null) developer.setPhoneNumber(request.phoneNumber());
        if (request.bio() != null) developer.setBio(request.bio());
        if (request.yearsOfExperience() != null) developer.setYearsOfExperience(request.yearsOfExperience().doubleValue());
        if (request.githubUrl() != null) developer.setGithubInURL(request.githubUrl());
        if (request.linkedInUrl() != null) developer.setLinkedInURL(request.linkedInUrl());
        if (request.city() != null) developer.setCity(request.city());
        if (request.skills() != null) developer.setSkills(skillResolver.resolve(request.skills()));

        return DeveloperResponse.from(developerRepository.saveAndFlush(developer));
    }

    private Developer findOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + id));
    }

    /** Rejects an email / phone already used by a DIFFERENT developer (selfId = developer being updated, or null). */
    private void assertUnique(String email, String phone, Long selfId) {
        if (email != null) {
            developerRepository.findByEmail(email).filter(d -> !d.getId().equals(selfId)).ifPresent(d -> {
                throw new DuplicateResourceException("A developer with this email already exists");
            });
        }
        if (phone != null) {
            developerRepository.findByPhoneNumber(phone).filter(d -> !d.getId().equals(selfId)).ifPresent(d -> {
                throw new DuplicateResourceException("A developer with this phone number already exists");
            });
        }
    }
}
