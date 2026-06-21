package com.ritik;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * InterviewController - REST APIs for the AI mock interview session.
 *
 * Protected endpoints (JWT required):
 * POST /api/interview/start  - Start interview, get first question
 * POST /api/interview/answer - Submit answer, get feedback + next question
 * POST /api/interview/end    - End interview, get final report
 */
@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    /**
     * POST /api/interview/start
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, String>> startInterview(
            @RequestParam String language,
            @RequestParam String experience) {
        try {
            Map<String, String> response = interviewService.startInterview(language, experience);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to start interview: " + e.getMessage()));
        }
    }

    /**
     * POST /api/interview/answer
     */
    @PostMapping("/answer")
    public ResponseEntity<FeedbackResponse> submitAnswer(@RequestBody InterviewRequest request) {
        try {
            FeedbackResponse response = interviewService.submitAnswer(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new FeedbackResponse("Error getting feedback: " + e.getMessage(),
                            "Please try again.", false, "0/10", false));
        }
    }

    /**
     * POST /api/interview/end
     */
    @PostMapping("/end")
    public ResponseEntity<Map<String, String>> endInterview(
            @RequestBody InterviewRequest request,
            @RequestParam(defaultValue = "5") int totalQuestions) {
        try {
            Map<String, String> response = interviewService.endInterview(request, totalQuestions);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to generate report: " + e.getMessage()));
        }
    }
}
