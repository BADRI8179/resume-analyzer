package com.resumeanalyzer.dto;

import com.resumeanalyzer.analysis.AtsReport;
import com.resumeanalyzer.analysis.JdMatchResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResponse {
    private Long id;
    private String targetRole;
    private String resumeText;
    private Integer overallScore;
    private Double keywordMatchPercentage;
    private String keywordBankRole;
    private List<String> strengths;
    private List<String> weaknesses;
    private List<String> suggestions;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private boolean fromCache; // true when an identical earlier scan was returned instead of calling the AI
    private AtsReport ats;
    private JdMatchResult jdMatch; // null when no job description was supplied
    private LocalDateTime createdAt;
}
