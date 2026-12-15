package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    /** 200 with a (possibly empty) list. */
    @GetMapping
    public ResponseEntity<List<DeveloperSummaryResponse>> getAllDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    /** 200, or 404 if the developer does not exist. */
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    /** GET /api/v1/developers/search?skill=java ; 400 if "skill" is missing. */
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperSummaryResponse>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDeveloperBySkill(skill));
    }

    /** 201 + Location; 400 validation; 409 duplicate email/phone. */
    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(@Valid @RequestBody CreateDeveloperRequest request) {
        DeveloperResponse created = developerService.createDeveloper(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** Full replacement. 200, 400, 404 or 409. */
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
                                                              @Valid @RequestBody ReplaceDeveloperRequest request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    /** Partial update: omitted/null fields stay unchanged. 200, 400, 404 or 409. */
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable Long id,
                                                             @Valid @RequestBody PatchDeveloperRequest request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }
}
