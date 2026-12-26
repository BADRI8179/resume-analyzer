package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.AnalysisResponse;
import com.resumeanalyzer.dto.AnalyzeRequest;
import com.resumeanalyzer.dto.BulletRewriteRequest;
import com.resumeanalyzer.dto.BulletRewriteResponse;
import com.resumeanalyzer.dto.CoverLetterResponse;
import com.resumeanalyzer.dto.InterviewQuestion;
import com.resumeanalyzer.exception.ApiException;
import com.resumeanalyzer.service.AnalysisService;
import com.resumeanalyzer.service.ResumeFileExtractionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/analyses")
@RequiredArgsConstructor
@Tag(name = "Analyses", description = "Submit a resume for AI + keyword scoring, and view past results. Requires a Bearer token.")
public class AnalysisController {

    private final AnalysisService analysisService;
    private final ResumeFileExtractionService resumeFileExtractionService;
    private final Validator validator;

    @Operation(summary = "Analyze pasted resume text", description = "Runs AI feedback and deterministic keyword matching against the given target role.")
    @PostMapping
    public ResponseEntity<AnalysisResponse> analyze(@Valid @RequestBody AnalyzeRequest request,
                                                      Authentication authentication) {
        String userEmail = authentication.getName();
        AnalysisResponse response = analysisService.analyze(userEmail, request);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Analyze an uploaded resume file",
            description = "Accepts a PDF or DOCX (max 5MB), extracts its text, then runs the same analysis pipeline as the pasted-text endpoint.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)
            )
    )
    @PostMapping(path = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<AnalysisResponse> analyzeUpload(
            @Parameter(description = "Resume file - .pdf or .docx, up to 5MB", schema = @Schema(type = "string", format = "binary"))
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "The role the candidate is targeting, e.g. \"Backend Developer\"")
            @RequestParam("targetRole") String targetRole,
            @Parameter(description = "Optional job description to match the resume against")
            @RequestParam(value = "jobDescription", required = false) String jobDescription,
            Authentication authentication) {
        // Extraction turns file-format problems (corrupt PDF, password-protected,
        // unsupported type) into clear ApiExceptions on its own.
        String resumeText = resumeFileExtractionService.extractText(file);

        AnalyzeRequest request = new AnalyzeRequest();
        request.setTargetRole(targetRole);
        request.setResumeText(resumeText);
        request.setJobDescription(jobDescription);

        // Manually run the same Jakarta Bean Validation rules that @Valid would
        // apply to the pasted-text endpoint (e.g. resume length bounds), since a
        // multipart request can't use @Valid on a body the way JSON requests can.
        Set<ConstraintViolation<AnalyzeRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining("; "));
            throw new ApiException(message, HttpStatus.BAD_REQUEST);
        }

        String userEmail = authentication.getName();
        AnalysisResponse response = analysisService.analyze(userEmail, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Generate interview questions",
            description = "AI-generated interview questions tailored to a saved analysis (its resume, target role and optional job description).")
    @PostMapping("/{id}/interview-prep")
    public ResponseEntity<List<InterviewQuestion>> interviewPrep(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(analysisService.interviewPrep(authentication.getName(), id));
    }

    @Operation(summary = "Generate a cover letter",
            description = "AI-written cover letter for a saved analysis, using only facts from the resume (and job description if given).")
    @PostMapping("/{id}/cover-letter")
    public ResponseEntity<CoverLetterResponse> coverLetter(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(new CoverLetterResponse(analysisService.coverLetter(authentication.getName(), id)));
    }

    @Operation(summary = "Rewrite a resume bullet",
            description = "Returns three stronger, truthful phrasings of one bullet point for the given target role.")
    @PostMapping("/rewrite-bullet")
    public ResponseEntity<BulletRewriteResponse> rewriteBullet(@Valid @RequestBody BulletRewriteRequest request,
                                                               Authentication authentication) {
        return ResponseEntity.ok(new BulletRewriteResponse(
                analysisService.rewriteBullet(authentication.getName(), request.getBullet(), request.getTargetRole())));
    }

    @Operation(summary = "List past analyses", description = "Returns the authenticated user's analysis history, most recent first.")
    @GetMapping
    public ResponseEntity<List<AnalysisResponse>> history(Authentication authentication) {
        String userEmail = authentication.getName();
        return ResponseEntity.ok(analysisService.getHistory(userEmail));
    }
}
