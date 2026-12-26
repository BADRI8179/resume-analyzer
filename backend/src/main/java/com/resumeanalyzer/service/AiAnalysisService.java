package com.resumeanalyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyzer.dto.AiAnalysisResult;
import com.resumeanalyzer.dto.InterviewQuestion;
import com.resumeanalyzer.exception.ApiException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Calls Google's Gemini API to analyze resumes. Uses the Gemini Developer API's
 * free tier - no credit card, no local install, just an API key from
 * https://aistudio.google.com (Get API key).
 *
 * Note: on the free tier, Google may use request inputs to improve its products.
 * See https://ai.google.dev/gemini-api/terms for current terms before sending
 * sensitive data.
 */
@Service
@Slf4j
public class AiAnalysisService {

    private static final String API_BASE = "https://generativelanguage.googleapis.com/v1beta/models/";

    // Tried in order if the configured model fails. Built directly from models
    // confirmed present via GET /v1beta/models on a real account key, rather than
    // guessed names - Google's free-tier Flash lineup changes every few weeks, and
    // individual models can also be intermittently unavailable independent of role
    // or request content. A longer, verified list makes a single flaky model far
    // less likely to take down every request.
    private static final List<String> FALLBACK_MODELS = List.of(
            "gemini-3.6-flash",
            "gemini-flash-latest",
            "gemini-3.7-flash",
            "gemini-3.8-flash",
            "gemini-2.5-flash-lite",
            "gemini-3.5-flash",
            "gemini-3.1-flash-lite",
            "gemini-2.5-flash"
    );

    // 503 (overloaded) and 429 (rate-limited) are usually transient on the free tier -
    // retry the same model this many times, with increasing delay, before giving up on it.
    private static final int MAX_RETRIES_PER_MODEL = 3;
    private static final long BASE_BACKOFF_MS = 1000;

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.gemini.api-key}")
    private String apiKey;

    @Value("${app.gemini.model}")
    private String model;

    public AiAnalysisService() {
        this.restClient = RestClient.builder().build();
    }

    @PostConstruct
    void checkApiKeyConfigured() {
        if (apiKey != null) {
            apiKey = apiKey.trim();
        }
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("GEMINI_API_KEY is not set. Resume analysis requests will fail until it is configured. " +
                    "Get a free key (no credit card) at https://aistudio.google.com");
        } else {
            log.info("AI analysis backed by Gemini API. Configured model: '{}' (falls back through {} if retired).",
                    model, FALLBACK_MODELS);
        }
    }

    public AiAnalysisResult analyzeResume(String resumeText, String targetRole) {
        Map<String, Object> resultSchema = Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "overallScore", Map.of("type", "INTEGER"),
                        "strengths", Map.of("type", "ARRAY", "items", Map.of("type", "STRING")),
                        "weaknesses", Map.of("type", "ARRAY", "items", Map.of("type", "STRING")),
                        "suggestions", Map.of("type", "ARRAY", "items", Map.of("type", "STRING"))
                ),
                "required", List.of("overallScore", "strengths", "weaknesses", "suggestions")
        );

        return parseModelJson(generateStructured(buildSystemPrompt(targetRole), resumeText, resultSchema, 2048));
    }

    /** Generates 8 tailored interview questions (technical, behavioral and resume-probing). */
    public List<InterviewQuestion> generateInterviewQuestions(String resumeText, String targetRole, String jobDescription) {
        Map<String, Object> itemSchema = Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "question", Map.of("type", "STRING"),
                        "category", Map.of("type", "STRING"),
                        "tip", Map.of("type", "STRING")
                ),
                "required", List.of("question", "category", "tip")
        );
        Map<String, Object> schema = Map.of(
                "type", "OBJECT",
                "properties", Map.of("questions", Map.of("type", "ARRAY", "items", itemSchema)),
                "required", List.of("questions")
        );

        String systemPrompt = """
                You are an experienced interviewer hiring for the role: "%s".
                Read the candidate's resume%s and write exactly 8 interview questions this specific candidate
                is likely to be asked: 4 technical questions about technologies and projects that appear on
                the resume, 2 behavioral questions, and 2 questions that probe gaps or weak spots in the resume.
                For each question give a category (one of "Technical", "Behavioral", "Resume gap") and a one
                or two sentence tip on how to answer it well. Respond with ONLY JSON matching the schema.
                """.formatted(targetRole, jobDescription == null || jobDescription.isBlank()
                ? "" : " and the job description that follows it");

        String userText = jobDescription == null || jobDescription.isBlank()
                ? resumeText
                : resumeText + "\n\n--- JOB DESCRIPTION ---\n" + jobDescription;

        String raw = generateStructured(systemPrompt, userText, schema, 3072);
        try {
            JsonNode node = objectMapper.readTree(stripFences(raw)).path("questions");
            List<InterviewQuestion> out = new ArrayList<>();
            for (JsonNode q : node) {
                String question = q.path("question").asText("").trim();
                if (question.isEmpty()) continue;
                out.add(new InterviewQuestion(question, q.path("category").asText("Technical"), q.path("tip").asText("")));
            }
            if (out.isEmpty()) throw new IllegalStateException("no questions returned");
            return out;
        } catch (Exception e) {
            log.error("Failed to parse interview questions. Raw text was: {}", raw, e);
            throw new ApiException("Could not generate interview questions. Please try again.", HttpStatus.BAD_GATEWAY);
        }
    }

    /** Writes a tailored cover letter (plain text, about 250 words) from a saved resume. */
    public String generateCoverLetter(String resumeText, String targetRole, String jobDescription, String candidateName) {
        Map<String, Object> schema = Map.of(
                "type", "OBJECT",
                "properties", Map.of("coverLetter", Map.of("type", "STRING")),
                "required", List.of("coverLetter"));
        boolean hasJd = jobDescription != null && !jobDescription.isBlank();
        String systemPrompt = """
                You write concise, specific cover letters for the role: "%s". The candidate's name is %s.
                Use ONLY facts that appear in the resume%s. Do not invent employers, numbers or skills.
                Write about 250 words in 3 short paragraphs: why this role, two concrete proof points from
                the resume, and a confident close. No placeholders like [Company]; address it "Dear Hiring Team".
                Respond with ONLY JSON matching the schema.
                """.formatted(targetRole, candidateName, hasJd ? " and the job description" : "");
        String userText = hasJd ? resumeText + "\n\n--- JOB DESCRIPTION ---\n" + jobDescription : resumeText;
        String raw = generateStructured(systemPrompt, userText, schema, 2048);
        try {
            String letter = objectMapper.readTree(stripFences(raw)).path("coverLetter").asText("").trim();
            if (letter.isEmpty()) throw new IllegalStateException("empty letter");
            return letter;
        } catch (Exception e) {
            log.error("Failed to parse cover letter. Raw text was: {}", raw, e);
            throw new ApiException("Could not generate the cover letter. Please try again.", HttpStatus.BAD_GATEWAY);
        }
    }

    /** Rewrites one weak resume bullet three ways, without inventing facts. */
    public List<String> rewriteBullet(String bullet, String targetRole) {
        Map<String, Object> schema = Map.of(
                "type", "OBJECT",
                "properties", Map.of("rewrites", Map.of("type", "ARRAY", "items", Map.of("type", "STRING"))),
                "required", List.of("rewrites"));
        String systemPrompt = """
                You improve resume bullet points for someone targeting the role: "%s".
                Rewrite the user's bullet 3 different ways. Each starts with a strong action verb, is one line
                (under 28 words), and stays truthful: keep every fact from the original. Where the original has
                no number, use a clearly marked placeholder like [X%%] or [N users] for the candidate to fill in;
                never invent figures. Respond with ONLY JSON matching the schema.
                """.formatted(targetRole);
        String raw = generateStructured(systemPrompt, bullet, schema, 1024);
        try {
            List<String> out = new ArrayList<>();
            for (JsonNode n : objectMapper.readTree(stripFences(raw)).path("rewrites")) {
                String t = n.asText("").trim();
                if (!t.isEmpty()) out.add(t);
            }
            if (out.isEmpty()) throw new IllegalStateException("no rewrites");
            return out;
        } catch (Exception e) {
            log.error("Failed to parse bullet rewrites. Raw text was: {}", raw, e);
            throw new ApiException("Could not rewrite that bullet. Please try again.", HttpStatus.BAD_GATEWAY);
        }
    }

    /**
     * Shared Gemini call: model fallback chain, retry/backoff and error mapping live here so
     * every AI feature gets the same resilience. Returns the raw JSON text from the model.
     */
    private String generateStructured(String systemPrompt, String userText,
                                      Map<String, Object> resultSchema, int maxTokens) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(
                    "AI analysis is not configured on this server. Set the GEMINI_API_KEY environment variable " +
                            "(get a free key at https://aistudio.google.com) and restart the backend.",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }


        Map<String, Object> requestBody = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", userText)))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        // Constrains Gemini to this exact shape, not just "valid JSON in general" -
                        // responseMimeType alone doesn't guarantee the schema our code expects.
                        "responseSchema", resultSchema,
                        // Generous headroom for models that spend part of this budget on internal
                        // "thinking" before the visible answer, so the actual JSON doesn't get
                        // truncated. Deliberately NOT setting thinkingConfig/thinkingBudget here -
                        // some models in the fallback chain reject thinkingBudget:0 with a 400
                        // (mandatory minimum thinking), so it's safer to just leave it unset and
                        // let each model use its own default.
                        "maxOutputTokens", maxTokens,
                        "temperature", 0.3
                )
        );

        // Try the configured model first, then fall back through known-good model
        // names if it's unavailable (retired, or persistently overloaded).
        List<String> modelsToTry = new ArrayList<>();
        modelsToTry.add(model);
        FALLBACK_MODELS.stream().filter(m -> !m.equals(model)).forEach(modelsToTry::add);

        RestClientResponseException lastFailure = null;

        for (String candidateModel : modelsToTry) {
            // Auth via ?key= query param - confirmed working against this account/key
            // via a direct browser test, so used here instead of the header form.
            String uri = API_BASE + candidateModel + ":generateContent?key=" + apiKey;

            // 503 (overloaded) and 429 (rate limited) are usually transient - worth a
            // couple of short retries on the SAME model before giving up on it entirely.
            for (int attempt = 1; attempt <= MAX_RETRIES_PER_MODEL; attempt++) {
                log.info("Calling Gemini: POST {}", API_BASE + candidateModel + ":generateContent?key=***");
                try {
                    JsonNode response = restClient.post()
                            .uri(uri)
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(requestBody)
                            .retrieve()
                            .body(JsonNode.class);

                    if (!candidateModel.equals(model)) {
                        log.warn("Configured model '{}' was unavailable. Successfully used fallback '{}' - " +
                                "consider updating GEMINI_MODEL to '{}' to skip this retry next time.",
                                model, candidateModel, candidateModel);
                    }

                    return extractContent(response);

                } catch (RestClientResponseException e) {
                    lastFailure = e;
                    int status = e.getStatusCode().value();

                    if (status == 404 || status == 400) {
                        // A 400 here has turned out in practice to mean "this specific model
                        // rejected a request field" (e.g. some models reject certain
                        // generationConfig options others accept) rather than a universally
                        // malformed request - so it's worth trying the next model rather than
                        // failing immediately, the same as a retired-model 404.
                        log.warn("Model '{}' rejected the request ({}) - body: {} - trying next fallback if available.",
                                candidateModel, status, e.getResponseBodyAsString());
                        break;
                    }

                    if (status == 503 || status == 429) {
                        log.warn("Model '{}' returned {} (attempt {}/{}) - {}",
                                candidateModel, status, attempt, MAX_RETRIES_PER_MODEL,
                                attempt < MAX_RETRIES_PER_MODEL ? "retrying shortly." : "giving up on this model.");
                        if (attempt < MAX_RETRIES_PER_MODEL) {
                            sleepBackoff(attempt);
                            continue; // retry the same model
                        }
                        break; // exhausted retries on this model - move to the next candidate
                    }

                    // Auth failures won't be fixed by retrying or switching models - fail immediately.
                    log.error("Gemini API returned {} - body: {}", e.getStatusCode(), e.getResponseBodyAsString());
                    String message = switch (status) {
                        case 401, 403 -> "AI service authentication failed. Check that GEMINI_API_KEY is set correctly.";
                        default -> "The AI service returned an error (" + status + "). Please try again.";
                    };
                    throw new ApiException(message, HttpStatus.BAD_GATEWAY);

                } catch (ResourceAccessException e) {
                    log.error("Could not reach the Gemini API", e);
                    throw new ApiException(
                            "Could not reach the AI service. Check the server's network access to generativelanguage.googleapis.com.",
                            HttpStatus.SERVICE_UNAVAILABLE
                    );
                }
            }
        }

        // Every candidate model failed (retired, rejected the request, or still
        // overloaded/rate-limited after retries).
        int lastStatus = lastFailure != null ? lastFailure.getStatusCode().value() : 0;
        log.error("All model candidates {} failed. Last status: {}.", modelsToTry, lastStatus, lastFailure);

        String message;
        if (lastStatus == 503 || lastStatus == 429) {
            message = "The AI service is overloaded or rate-limited right now, even after retrying. Please try again in a minute.";
        } else if (lastStatus == 400) {
            message = "The AI service rejected the request on every available model. This usually indicates a bug " +
                    "in how the request was built, not an API key problem.";
        } else {
            message = "No configured AI model was found. Check https://ai.google.dev/gemini-api/docs/models for a " +
                    "current free-tier model name and set GEMINI_MODEL to it.";
        }
        throw new ApiException(message, HttpStatus.BAD_GATEWAY);
    }

    private void sleepBackoff(int attempt) {
        try {
            Thread.sleep(BASE_BACKOFF_MS * attempt);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    private String buildSystemPrompt(String targetRole) {
        return """
                You are an expert technical recruiter and resume reviewer.
                The user will send you the full text of a resume. The candidate is targeting the role: "%s".

                Analyze the resume against that target role and respond with ONLY a single valid JSON object,
                no markdown fences, no preamble, no explanation outside the JSON. The JSON must exactly match
                this shape:

                {
                  "overallScore": <integer 0-100>,
                  "strengths": [<3-5 short strings>],
                  "weaknesses": [<3-5 short strings>],
                  "suggestions": [<3-5 short, actionable strings>]
                }
                """.formatted(targetRole);
    }

    private String extractContent(JsonNode response) {
        // Gemini response shape: { "candidates": [ { "content": { "parts": [ { "text": "..." } ] } } ] }
        JsonNode textNode = response == null ? null
                : response.path("candidates").path(0).path("content").path("parts").path(0).path("text");

        if (textNode == null || textNode.isMissingNode() || textNode.asText().isBlank()) {
            log.error("Unexpected Gemini response shape: {}", response);

            // A blocked/empty response often shows up as a finishReason instead of content.
            String finishReason = response == null ? null
                    : response.path("candidates").path(0).path("finishReason").asText(null);
            String message = finishReason != null
                    ? "The AI service did not return a result (reason: " + finishReason + "). Please try again."
                    : "The AI service returned an unexpected response.";
            throw new ApiException(message, HttpStatus.BAD_GATEWAY);
        }

        return textNode.asText();
    }

    private String stripFences(String rawText) {
        return rawText.trim()
                .replaceAll("^```json", "")
                .replaceAll("^```", "")
                .replaceAll("```$", "")
                .trim();
    }

    private AiAnalysisResult parseModelJson(String rawText) {
        String cleaned = stripFences(rawText);

        try {
            AiAnalysisResult result = objectMapper.readValue(cleaned, AiAnalysisResult.class);

            if (result.getOverallScore() == null
                    || result.getOverallScore() < 0 || result.getOverallScore() > 100
                    || result.getStrengths() == null
                    || result.getWeaknesses() == null
                    || result.getSuggestions() == null) {
                throw new IllegalStateException("AI response failed structural validation");
            }

            return result;
        } catch (Exception e) {
            log.error("Failed to parse AI response as structured JSON. Raw text was: {}", cleaned, e);
            throw new ApiException("Could not process the AI analysis. Please try again.", HttpStatus.BAD_GATEWAY);
        }
    }
}
