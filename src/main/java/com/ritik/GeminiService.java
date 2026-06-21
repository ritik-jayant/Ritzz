package com.ritik;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * GeminiService - Handles all communication with Google's Gemini API.
 */
@Service
public class GeminiService {

    private final RestTemplate restTemplate;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public GeminiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String generateFirstQuestion(String language, String experience) {
        String prompt = String.format(
            "You are an expert technical interviewer conducting a mock interview. " +
            "The candidate has chosen %s as their programming language and is at %s level. " +
            "Ask the FIRST interview question. " +
            "Keep it appropriate for %s level. " +
            "Ask only ONE question. Be conversational and encouraging. " +
            "Do NOT include any introduction, just ask the question directly.",
            language, experience, experience
        );
        return callGeminiAPI(prompt);
    }

    public String evaluateAnswerAndGetNext(InterviewRequest request) {
        StringBuilder historyContext = new StringBuilder();
        if (request.getConversationHistory() != null) {
            for (InterviewRequest.ConversationMessage msg : request.getConversationHistory()) {
                historyContext.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n");
            }
        }

        String prompt = String.format(
            "You are an expert technical interviewer for %s programming at %s level.\n\n" +
            "Conversation so far:\n%s\n" +
            "Latest question asked: %s\n" +
            "Student's answer: %s\n\n" +
            "Please respond in this EXACT format:\n" +
            "FEEDBACK: [Evaluate the answer. Mention what was correct, what was missing, and give improvement suggestions. Be encouraging but honest. 2-4 sentences.]\n" +
            "SCORE: [X/10]\n" +
            "CORRECT: [YES or NO]\n" +
            "NEXT_QUESTION: [Ask the next interview question. Make it progressively appropriate based on their performance. Just the question, no preamble.]\n\n" +
            "Keep feedback encouraging and educational.",
            request.getLanguage(),
            request.getExperience(),
            historyContext.toString(),
            request.getQuestion(),
            request.getStudentAnswer()
        );

        return callGeminiAPI(prompt);
    }

    public String generateFinalReport(String language, String experience,
                                      List<InterviewRequest.ConversationMessage> conversationHistory,
                                      int totalQuestions) {
        StringBuilder historyContext = new StringBuilder();
        if (conversationHistory != null) {
            for (InterviewRequest.ConversationMessage msg : conversationHistory) {
                historyContext.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n");
            }
        }

        String prompt = String.format(
            "You are an expert technical interviewer. A mock interview for %s (%s level) has just ended.\n\n" +
            "Full interview transcript:\n%s\n\n" +
            "Generate a comprehensive final performance report in this format:\n\n" +
            "INTERVIEW PERFORMANCE REPORT\n" +
            "================================\n" +
            "Total Questions Asked: %d\n\n" +
            "STRENGTHS:\n[List 2-3 things the candidate did well]\n\n" +
            "AREAS TO IMPROVE:\n[List 2-3 weak topics or gaps]\n\n" +
            "IMPROVEMENT SUGGESTIONS:\n[Specific study recommendations]\n\n" +
            "OVERALL SCORE: [X/100]\n\n" +
            "SUMMARY:\n[2-3 sentence overall assessment and encouragement]\n\n" +
            "Keep the report professional, specific, and encouraging.",
            language, experience,
            historyContext.toString(),
            totalQuestions
        );

        return callGeminiAPI(prompt);
    }

    @SuppressWarnings("unchecked")
    private String callGeminiAPI(String prompt) {
        try {
            String url = apiUrl + "?key=" + apiKey;

            Map<String, Object> requestBody = new HashMap<>();
            List<Map<String, Object>> contents = new ArrayList<>();
            Map<String, Object> content = new HashMap<>();
            content.put("role", "user");

            List<Map<String, String>> parts = new ArrayList<>();
            Map<String, String> part = new HashMap<>();
            part.put("text", prompt);
            parts.add(part);

            content.put("parts", parts);
            contents.add(content);
            requestBody.put("contents", contents);

            Map<String, Object> generationConfig = new HashMap<>();
            generationConfig.put("temperature", 0.7);
            generationConfig.put("maxOutputTokens", 1000);
            requestBody.put("generationConfig", generationConfig);

            Map<String, Object> response = restTemplate.postForObject(url, requestBody, Map.class);

            if (response != null && response.containsKey("candidates")) {
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
                if (!candidates.isEmpty()) {
                    Map<String, Object> firstCandidate = candidates.get(0);
                    Map<String, Object> candidateContent = (Map<String, Object>) firstCandidate.get("content");
                    List<Map<String, Object>> responseParts = (List<Map<String, Object>>) candidateContent.get("parts");
                    if (!responseParts.isEmpty()) {
                        return (String) responseParts.get(0).get("text");
                    }
                }
            }

            return "I apologize, I couldn't generate a response. Please try again.";

        } catch (Exception e) {
            e.printStackTrace();
            return "Error communicating with Ritzz. Error: " + e.getMessage();
        }
    }
}
