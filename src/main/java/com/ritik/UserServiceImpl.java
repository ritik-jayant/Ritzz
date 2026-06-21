package com.ritik;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * UserServiceImpl - Handles user profile operations.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    
    

    public UserServiceImpl(UserRepository userRepository) {
		super();
		this.userRepository = userRepository;
	}

	/**
     * Fetch current user's profile by email (extracted from JWT).
     */
    @Override
    public Map<String, String> getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, String> profile = new HashMap<>();
        profile.put("fullName", user.getFullName());
        profile.put("email", user.getEmail());
        profile.put("language", user.getLanguage() != null ? user.getLanguage() : "");
        profile.put("experience", user.getExperience() != null ? user.getExperience() : "");
        return profile;
    }

    /**
     * Save user's selected language and experience level.
     */
    @Override
    public Map<String, String> updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update only the fields that were sent
        if (request.getLanguage() != null && !request.getLanguage().isEmpty()) {
            user.setLanguage(request.getLanguage());
        }
        if (request.getExperience() != null && !request.getExperience().isEmpty()) {
            user.setExperience(request.getExperience());
        }

        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Profile updated successfully");
        response.put("language", user.getLanguage());
        response.put("experience", user.getExperience());
        return response;
    }
}
