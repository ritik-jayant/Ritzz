package com.ritik;


import java.util.Map;

/**
 * InterviewService interface - defines the interview session operations.
 */
public interface InterviewService {

    /**
     * Start a new interview session. Returns the first question.
     */
    Map<String, String> startInterview(String language, String experience);

    /**
     * Submit student answer, get AI feedback + next question.
     */
    FeedbackResponse submitAnswer(InterviewRequest request);

    /**
     * End the interview and generate the final performance report.
     */
    Map<String, String> endInterview(InterviewRequest request, int totalQuestions);
}