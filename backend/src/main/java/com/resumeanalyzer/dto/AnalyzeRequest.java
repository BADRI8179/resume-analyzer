package com.resumeanalyzer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AnalyzeRequest {

    @NotBlank(message = "Target role is required")
    @Size(max = 100, message = "Target role must be under 100 characters")
    private String targetRole;

    @NotBlank(message = "Resume text is required")
    @Size(min = 50, max = 20000, message = "Resume text must be between 50 and 20000 characters")
    private String resumeText;

    // Optional: paste a job posting to get a deterministic match against it.
    @Size(max = 10000, message = "Job description must be under 10000 characters")
    private String jobDescription;
}
