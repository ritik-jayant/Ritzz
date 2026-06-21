package com.ritik;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * InterviewServiceImpl - Manages the AI interview session flow.
 */
@Service
public class InterviewServiceImpl implements InterviewService {

    private final GeminiService geminiService;

    public InterviewServiceImpl(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @Override
    public Map<String, String> startInterview(String language, String experience) {
        String firstQuestion = geminiService.generateFirstQuestion(language, experience);
        Map<String, String> response = new HashMap<>();
        response.put("question", firstQuestion);
        response.put("message", "Interview started! Good luck!");
        return response;
    }

    @Override
    public FeedbackResponse submitAnswer(InterviewRequest request) {
        String geminiResponse = geminiService.evaluateAnswerAndGetNext(request);

        String feedback     = extractSection(geminiResponse, "FEEDBACK:", "SCORE:");
        String score        = extractSection(geminiResponse, "SCORE:", "CORRECT:");
        String correctStr   = extractSection(geminiResponse, "CORRECT:", "NEXT_QUESTION:");
        String nextQuestion = extractAfter(geminiResponse, "NEXT_QUESTION:");

        boolean isCorrect = correctStr != null && correctStr.trim().toUpperCase().contains("YES");

        if (feedback == null || feedback.isEmpty())      feedback = geminiResponse;
        if (nextQuestion == null || nextQuestion.isEmpty()) nextQuestion = "Can you tell me more about your experience with " + request.getLanguage() + "?";
        if (score == null || score.isEmpty())            score = "N/A";

        return new FeedbackResponse(
                feedback.trim(),
                nextQuestion.trim(),
                isCorrect,
                score.trim(),
                false
        );
    }

    @Override
    public Map<String, String> endInterview(InterviewRequest request, int totalQuestions) {
        String finalReport = geminiService.generateFinalReport(
                request.getLanguage(),
                request.getExperience(),
                request.getConversationHistory(),
                totalQuestions
        );
        Map<String, String> response = new HashMap<>();
        response.put("report", finalReport);
        response.put("message", "Interview completed! Here is your performance report.");
        return response;
    }

    private String extractSection(String text, String startLabel, String endLabel) {
        if (text == null) return "";
        int startIdx = text.indexOf(startLabel);
        if (startIdx == -1) return "";
        startIdx += startLabel.length();
        int endIdx = text.indexOf(endLabel, startIdx);
        if (endIdx == -1) return text.substring(startIdx).trim();
        return text.substring(startIdx, endIdx).trim();
    }

    private String extractAfter(String text, String label) {
        if (text == null) return "";
        int idx = text.indexOf(label);
        if (idx == -1) return "";
        return text.substring(idx + label.length()).trim();
    }
}
