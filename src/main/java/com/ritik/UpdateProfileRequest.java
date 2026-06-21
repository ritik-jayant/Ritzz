package com.ritik;

import lombok.Data;

/**
 * UpdateProfileRequest DTO - used when student selects language and experience level.
 */
@Data
public class UpdateProfileRequest {
    private String language;    // Java, Python, JavaScript, C++, SQL
    private String experience;  // Beginner, Intermediate, Advanced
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
	public UpdateProfileRequest(String language, String experience) {
		super();
		this.language = language;
		this.experience = experience;
	}
    
    
    
}