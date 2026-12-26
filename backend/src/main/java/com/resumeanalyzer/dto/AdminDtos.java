package com.resumeanalyzer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Request/response shapes for the admin panel. */
public final class AdminDtos {

    private AdminDtos() {}

    public record CountItem(String name, long count) {}

    public record AdminStats(
            long totalUsers,
            long totalAnalyses,
            double averageScore,
            long analysesLast7Days,
            List<CountItem> topRoles,
            List<CountItem> topMissingKeywords
    ) {}

    public record RoleSummary(String role, long keywordCount) {}

    public record KeywordItem(Long id, String keyword) {}

    public record KeywordRequest(
            @NotBlank(message = "Role is required")
            @Size(max = 100, message = "Role must be under 100 characters")
            String role,
            @NotBlank(message = "Keyword is required")
            @Size(max = 100, message = "Keyword must be under 100 characters")
            String keyword
    ) {}
}
