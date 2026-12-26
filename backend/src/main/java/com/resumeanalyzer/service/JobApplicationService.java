package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.JobApplicationDtos.JobApplicationRequest;
import com.resumeanalyzer.dto.JobApplicationDtos.JobApplicationResponse;
import com.resumeanalyzer.entity.JobApplication;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.exception.ApiException;
import com.resumeanalyzer.repository.AnalysisRepository;
import com.resumeanalyzer.repository.JobApplicationRepository;
import com.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final AnalysisRepository analysisRepository;
    private final UserRepository userRepository;

    public List<JobApplicationResponse> list(String userEmail) {
        return applicationRepository.findByUserOrderByUpdatedAtDesc(user(userEmail)).stream()
                .map(JobApplicationService::toResponse)
                .toList();
    }

    public JobApplicationResponse create(String userEmail, JobApplicationRequest request) {
        User user = user(userEmail);
        requireOwnAnalysis(user, request.analysisId());
        JobApplication saved = applicationRepository.save(JobApplication.builder()
                .user(user)
                .company(request.company().trim())
                .jobTitle(request.jobTitle().trim())
                .status(request.status())
                .jobUrl(blankToNull(request.jobUrl()))
                .notes(blankToNull(request.notes()))
                .analysisId(request.analysisId())
                .appliedDate(request.appliedDate())
                .build());
        return toResponse(saved);
    }

    public JobApplicationResponse update(String userEmail, Long id, JobApplicationRequest request) {
        User user = user(userEmail);
        JobApplication app = applicationRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));
        requireOwnAnalysis(user, request.analysisId());
        app.setCompany(request.company().trim());
        app.setJobTitle(request.jobTitle().trim());
        app.setStatus(request.status());
        app.setJobUrl(blankToNull(request.jobUrl()));
        app.setNotes(blankToNull(request.notes()));
        app.setAnalysisId(request.analysisId());
        app.setAppliedDate(request.appliedDate());
        return toResponse(applicationRepository.save(app));
    }

    public void delete(String userEmail, Long id) {
        JobApplication app = applicationRepository.findByIdAndUser(id, user(userEmail))
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));
        applicationRepository.delete(app);
    }

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }

    /** A linked scan must belong to the same user, so one user can never attach another's analysis. */
    private void requireOwnAnalysis(User user, Long analysisId) {
        if (analysisId != null && analysisRepository.findByIdAndUser(analysisId, user).isEmpty()) {
            throw new ApiException("Linked analysis not found", HttpStatus.NOT_FOUND);
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    static JobApplicationResponse toResponse(JobApplication a) {
        return new JobApplicationResponse(a.getId(), a.getCompany(), a.getJobTitle(), a.getStatus(),
                a.getJobUrl(), a.getNotes(), a.getAnalysisId(), a.getAppliedDate(), a.getCreatedAt(), a.getUpdatedAt());
    }
}
