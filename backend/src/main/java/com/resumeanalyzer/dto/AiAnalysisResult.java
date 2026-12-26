package com.resumeanalyzer.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Shape of the JSON we instruct the model to return when analyzing a resume.
 * Kept intentionally narrow and strict so the backend can validate the
 * model's output before persisting it.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiAnalysisResult {
    private Integer overallScore; // 0-100
    private List<String> strengths;
    private List<String> weaknesses;
    private List<String> suggestions;
}
