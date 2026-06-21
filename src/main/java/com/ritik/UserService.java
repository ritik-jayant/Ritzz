package com.ritik;

import java.util.Map;

/**
 * UserService interface - defines user profile operations.
 */
public interface UserService {

    /**
     * Get the currently logged-in user's profile data.
     */
    Map<String, String> getUserProfile(String email);

    /**
     * Update the user's selected programming language and experience level.
     */
    Map<String, String> updateProfile(String email, UpdateProfileRequest request);
    
    
}