package com.resumeanalyzer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class JobApplicationDtos {

    private JobApplicationDtos() {}

    public record JobApplicationRequest(
            @NotBlank(message = "Company is required")
            @Size(max = 100, message = "Company must be under 100 characters")
            String company,

            @NotBlank(message = "Job title is required")
            @Size(max = 150, message = "Job title must be under 150 characters")
            String jobTitle,

            @NotBlank(message = "Status is required")
            @Pattern(regexp = "SAVED|APPLIED|INTERVIEW|OFFER|REJECTED",
                    message = "Status must be SAVED, APPLIED, INTERVIEW, OFFER or REJECTED")
            String status,

            @Size(max = 500, message = "Job link must be under 500 characters")
            String jobUrl,

            @Size(max = 2000, message = "Notes must be under 2000 characters")
            String notes,

            Long analysisId,

            LocalDate appliedDate
    ) {}

    public record JobApplicationResponse(
            Long id,
            String company,
            String jobTitle,
            String status,
            String jobUrl,
            String notes,
            Long analysisId,
            LocalDate appliedDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}
}
