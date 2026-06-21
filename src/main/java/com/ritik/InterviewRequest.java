package com.ritik;


import lombok.Data;
import java.util.List;

/**
 * InterviewRequest DTO - sent from frontend when student submits an answer during interview.
 */
@Data
public class InterviewRequest {

    private String language;       // Programming language selected
    private String experience;     // Beginner / Intermediate / Advanced
    private String question;       // The question AI asked
    private String studentAnswer;  // Student's answer (typed or voice-transcribed)

    // Full conversation history for context (list of {role, content} maps)
    private List<ConversationMessage> conversationHistory;
    
	public String getLanguage() {
		return language;
	}
	public void setLanguage(String language) {
		this.language = language;
	}
	public String getExperience() {
		return experience;
	}
	public void setExperience(String experience) {
		this.experience = experience;
	}
	public String getQuestion() {
		return question;
	}
	public void setQuestion(String question) {
		this.question = question;
	}
	public String getStudentAnswer() {
		return studentAnswer;
	}
	public void setStudentAnswer(String studentAnswer) {
		this.studentAnswer = studentAnswer;
	}
	public List<ConversationMessage> getConversationHistory() {
		return conversationHistory;
	}
	public void setConversationHistory(List<ConversationMessage> conversationHistory) {
		this.conversationHistory = conversationHistory;
	}



	public InterviewRequest(String language, String experience, String question, String studentAnswer,
			List<ConversationMessage> conversationHistory) {
		super();
		this.language = language;
		this.experience = experience;
		this.question = question;
		this.studentAnswer = studentAnswer;
		this.conversationHistory = conversationHistory;
	}


	@Data
    public static class ConversationMessage {
        private String role;     // "user" or "model"
        private String content;  // message text
		public String getRole() {
			return role;
		}
		public void setRole(String role) {
			this.role = role;
		}
		public String getContent() {
			return content;
		}
		public void setContent(String content) {
			this.content = content;
		}
		public ConversationMessage(String role, String content) {
			super();
			this.role = role;
			this.content = content;
		}
        
    }
}
