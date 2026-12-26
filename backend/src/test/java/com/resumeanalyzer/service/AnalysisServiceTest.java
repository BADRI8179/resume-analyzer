package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.AiAnalysisResult;
import com.resumeanalyzer.dto.AnalysisResponse;
import com.resumeanalyzer.dto.AnalyzeRequest;
import com.resumeanalyzer.entity.Analysis;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.repository.AnalysisRepository;
import com.resumeanalyzer.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalysisServiceTest {

    @Mock
    private AiAnalysisService aiAnalysisService;
    @Mock
    private KeywordMatchService keywordMatchService;
    @Mock
    private AnalysisRepository analysisRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RateLimitService rateLimitService;

    @InjectMocks
    private AnalysisService analysisService;

    @Captor
    private ArgumentCaptor<Analysis> analysisCaptor;

    private final User user = User.builder()
            .id(1L)
            .email("jane@example.com")
            .fullName("Jane Doe")
            .password("hashed")
            .build();

    @Test
    void analyze_combinesAiAndKeywordResultsIntoPersistedAnalysisAndResponse() {
        AnalyzeRequest request = new AnalyzeRequest();
        request.setTargetRole("Backend Developer");
        request.setResumeText("Experienced Java and Spring Boot developer with 3 years building REST APIs.");

        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(user));

        AiAnalysisResult aiResult = new AiAnalysisResult();
        aiResult.setOverallScore(82);
        aiResult.setStrengths(List.of("Strong Java fundamentals"));
        aiResult.setWeaknesses(List.of("No mention of testing frameworks"));
        aiResult.setSuggestions(List.of("Add JUnit experience"));
        when(aiAnalysisService.analyzeResume(anyString(), anyString())).thenReturn(aiResult);

        KeywordMatchService.KeywordMatchResult keywordResult = new KeywordMatchService.KeywordMatchResult(
                75.0, List.of("java", "spring boot"), List.of("docker"), "Backend Developer"
        );
        when(keywordMatchService.match(anyString(), anyString())).thenReturn(keywordResult);

        // save() returns whatever was passed to it, like a real JPA save would for a new entity
        when(analysisRepository.save(any(Analysis.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AnalysisResponse response = analysisService.analyze("jane@example.com", request);

        // The response reflects both the AI result and the keyword result correctly
        assertThat(response.getOverallScore()).isEqualTo(82);
        assertThat(response.getKeywordMatchPercentage()).isEqualTo(75.0);
        assertThat(response.getKeywordBankRole()).isEqualTo("Backend Developer");
        assertThat(response.getStrengths()).containsExactly("Strong Java fundamentals");
        assertThat(response.getMatchedKeywords()).containsExactly("java", "spring boot");
        assertThat(response.getMissingKeywords()).containsExactly("docker");

        // What actually got persisted matches what the response claims - the two
        // must never drift apart, since history reads back from the persisted entity.
        verify_savedAnalysisMatchesResponse(response);
    }

    private void verify_savedAnalysisMatchesResponse(AnalysisResponse response) {
        verify(analysisRepository).save(analysisCaptor.capture());
        Analysis saved = analysisCaptor.getValue();

        assertThat(saved.getUser().getEmail()).isEqualTo("jane@example.com");
        assertThat(saved.getOverallScore()).isEqualTo(response.getOverallScore());
        assertThat(saved.getKeywordMatchPercentage()).isEqualTo(response.getKeywordMatchPercentage());
        assertThat(saved.getKeywordBankRole()).isEqualTo(response.getKeywordBankRole());
    }

    @Test
    void analyze_throwsWhenAuthenticatedUserNoLongerExists() {
        AnalyzeRequest request = new AnalyzeRequest();
        request.setTargetRole("Backend Developer");
        request.setResumeText("Some resume text that is long enough to pass validation checks.");

        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> analysisService.analyze("ghost@example.com", request))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void getHistory_returnsMostRecentAnalysesMappedToResponses() {
        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(user));

        Analysis pastAnalysis = Analysis.builder()
                .id(5L)
                .user(user)
                .targetRole("Frontend Developer")
                .resumeText("some resume text")
                .overallScore(70)
                .keywordMatchPercentage(60.0)
                .keywordBankRole("Frontend Developer")
                .strengths("[\"Good React fundamentals\"]")
                .weaknesses("[\"No TypeScript\"]")
                .suggestions("[\"Learn TypeScript\"]")
                .matchedKeywords("[\"react\"]")
                .missingKeywords("[\"typescript\"]")
                .build();

        when(analysisRepository.findByUserOrderByCreatedAtDesc(user)).thenReturn(List.of(pastAnalysis));

        List<AnalysisResponse> history = analysisService.getHistory("jane@example.com");

        assertThat(history).hasSize(1);
        assertThat(history.get(0).getTargetRole()).isEqualTo("Frontend Developer");
        assertThat(history.get(0).getStrengths()).containsExactly("Good React fundamentals");
        assertThat(history.get(0).getMatchedKeywords()).containsExactly("react");
    }
}
