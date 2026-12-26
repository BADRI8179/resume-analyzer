package com.resumeanalyzer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyzer.analysis.AtsChecker;
import com.resumeanalyzer.analysis.JobDescriptionMatcher;
import com.resumeanalyzer.dto.AiAnalysisResult;
import com.resumeanalyzer.dto.InterviewQuestion;
import com.resumeanalyzer.exception.ApiException;
import com.resumeanalyzer.support.ContentHasher;
import org.springframework.http.HttpStatus;
import com.resumeanalyzer.dto.AnalysisResponse;
import com.resumeanalyzer.dto.AnalyzeRequest;
import com.resumeanalyzer.entity.Analysis;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.repository.AnalysisRepository;
import com.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final AiAnalysisService aiAnalysisService;
    private final KeywordMatchService keywordMatchService;
    private final AnalysisRepository analysisRepository;
    private final UserRepository userRepository;
    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AnalysisResponse analyze(String userEmail, AnalyzeRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        // Identical scan already saved? Reuse it: instant, and it costs no AI quota.
        String contentHash = ContentHasher.sha256Hex(
                request.getTargetRole().toLowerCase(), request.getResumeText(), request.getJobDescription());
        var existing = analysisRepository.findFirstByUserAndContentHashOrderByCreatedAtDesc(user, contentHash);
        if (existing.isPresent()) {
            AnalysisResponse cached = toResponse(existing.get());
            cached.setFromCache(true);
            return cached;
        }

        rateLimitService.checkAiAllowed(userEmail);

        // 1. AI-driven qualitative feedback (score, strengths, weaknesses, suggestions)
        AiAnalysisResult aiResult = aiAnalysisService.analyzeResume(request.getResumeText(), request.getTargetRole());

        // 2. Deterministic, explainable keyword-match score
        KeywordMatchService.KeywordMatchResult keywordResult =
                keywordMatchService.match(request.getTargetRole(), request.getResumeText());

        Analysis analysis = Analysis.builder()
                .user(user)
                .targetRole(request.getTargetRole())
                .resumeText(request.getResumeText())
                .jobDescription(blankToNull(request.getJobDescription()))
                .contentHash(contentHash)
                .overallScore(aiResult.getOverallScore())
                .keywordMatchPercentage(keywordResult.percentage())
                .keywordBankRole(keywordResult.matchedRoleBank())
                .strengths(toJson(aiResult.getStrengths()))
                .weaknesses(toJson(aiResult.getWeaknesses()))
                .suggestions(toJson(aiResult.getSuggestions()))
                .matchedKeywords(toJson(keywordResult.matched()))
                .missingKeywords(toJson(keywordResult.missing()))
                .build();

        analysisRepository.save(analysis);

        return toResponse(analysis);
    }

    /** AI-generated interview questions tailored to one of the user's saved analyses. */
    public List<InterviewQuestion> interviewPrep(String userEmail, Long analysisId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        Analysis analysis = analysisRepository.findByIdAndUser(analysisId, user)
                .orElseThrow(() -> new ApiException("Analysis not found", HttpStatus.NOT_FOUND));
        rateLimitService.checkAiAllowed(userEmail);
        return aiAnalysisService.generateInterviewQuestions(
                analysis.getResumeText(), analysis.getTargetRole(), analysis.getJobDescription());
    }

    public String coverLetter(String userEmail, Long analysisId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        Analysis analysis = analysisRepository.findByIdAndUser(analysisId, user)
                .orElseThrow(() -> new ApiException("Analysis not found", HttpStatus.NOT_FOUND));
        rateLimitService.checkAiAllowed(userEmail);
        return aiAnalysisService.generateCoverLetter(
                analysis.getResumeText(), analysis.getTargetRole(), analysis.getJobDescription(), user.getFullName());
    }

    public List<String> rewriteBullet(String userEmail, String bullet, String targetRole) {
        rateLimitService.checkAiAllowed(userEmail);
        return aiAnalysisService.rewriteBullet(bullet, targetRole);
    }

    public List<AnalysisResponse> getHistory(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        return analysisRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AnalysisResponse toResponse(Analysis analysis) {
        return AnalysisResponse.builder()
                .id(analysis.getId())
                .targetRole(analysis.getTargetRole())
                .resumeText(analysis.getResumeText())
                .overallScore(analysis.getOverallScore())
                .keywordMatchPercentage(analysis.getKeywordMatchPercentage())
                .keywordBankRole(analysis.getKeywordBankRole())
                .strengths(fromJson(analysis.getStrengths()))
                .weaknesses(fromJson(analysis.getWeaknesses()))
                .suggestions(fromJson(analysis.getSuggestions()))
                .matchedKeywords(fromJson(analysis.getMatchedKeywords()))
                .missingKeywords(fromJson(analysis.getMissingKeywords()))
                .ats(AtsChecker.check(analysis.getResumeText()))
                .jdMatch(analysis.getJobDescription() == null ? null
                        : JobDescriptionMatcher.match(analysis.getJobDescription(), analysis.getResumeText()))
                .createdAt(analysis.getCreatedAt())
                .build();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    @SneakyThrows
    private String toJson(List<String> list) {
        return objectMapper.writeValueAsString(list);
    }

    @SneakyThrows
    private List<String> fromJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        return objectMapper.readValue(json, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
    }
}
