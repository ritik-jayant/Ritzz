package com.ritik;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * GeminiConfig - Configuration for the Google Gemini API.
 * Provides a RestTemplate bean for making HTTP calls to Gemini.
 */
@Configuration
public class GeminiConfig {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public String getApiKey() {
		return apiKey;
	}
	public void setApiKey(String apiKey) {
		this.apiKey = apiKey;
	}
	public String getApiUrl() {
		return apiUrl;
	}
	public void setApiUrl(String apiUrl) {
		this.apiUrl = apiUrl;
	}

	/**
     * RestTemplate is used to make HTTP POST requests to Gemini API.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
