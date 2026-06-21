package com.ritik;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * FeedbackResponse DTO - returned to frontend after AI evaluates student's answer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponse {

	private String feedback;      // AI feedback text on the student's answer
    private String nextQuestion;  // Next interview question from AI
    private boolean isCorrect;    // Whether the answer was correct/acceptable
    private String score;         // Score like "7/10"
    private boolean isFinal;      // True when this is the final report
	public String getFeedback() {
		return feedback;
	}
	public void setFeedback(String feedback) {
		this.feedback = feedback;
	}
	public String getNextQuestion() {
		return nextQuestion;
	}
	public void setNextQuestion(String nextQuestion) {
		this.nextQuestion = nextQuestion;
	}
	public boolean isCorrect() {
		return isCorrect;
	}
	public void setCorrect(boolean isCorrect) {
		this.isCorrect = isCorrect;
	}
	public String getScore() {
		return score;
	}
	public void setScore(String score) {
		this.score = score;
	}
	public boolean isFinal() {
		return isFinal;
	}
	public void setFinal(boolean isFinal) {
		this.isFinal = isFinal;
	}
	public FeedbackResponse(String feedback, String nextQuestion, boolean isCorrect, String score, boolean isFinal) {
		super();
		this.feedback = feedback;
		this.nextQuestion = nextQuestion;
		this.isCorrect = isCorrect;
		this.score = score;
		this.isFinal = isFinal;
	}
    
}