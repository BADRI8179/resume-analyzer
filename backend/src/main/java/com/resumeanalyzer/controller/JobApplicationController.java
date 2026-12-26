package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.JobApplicationDtos.JobApplicationRequest;
import com.resumeanalyzer.dto.JobApplicationDtos.JobApplicationResponse;
import com.resumeanalyzer.service.JobApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Job applications", description = "Track the jobs you are applying to")
@SecurityRequirement(name = "bearerAuth")
public class JobApplicationController {

    private final JobApplicationService service;

    @Operation(summary = "List my tracked applications")
    @GetMapping
    public List<JobApplicationResponse> list(Authentication auth) {
        return service.list(auth.getName());
    }

    @Operation(summary = "Track a new application")
    @PostMapping
    public ResponseEntity<JobApplicationResponse> create(@Valid @RequestBody JobApplicationRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(auth.getName(), request));
    }

    @Operation(summary = "Update an application, including its status")
    @PutMapping("/{id}")
    public JobApplicationResponse update(@PathVariable Long id, @Valid @RequestBody JobApplicationRequest request, Authentication auth) {
        return service.update(auth.getName(), id, request);
    }

    @Operation(summary = "Delete an application")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        service.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
