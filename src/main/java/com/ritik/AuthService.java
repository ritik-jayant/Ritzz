package com.ritik;



import java.util.Map;

/**
 * AuthService interface - defines contract for authentication operations.
 */
public interface AuthService {

    /**
     * Register a new student on the platform.
     * @param request signup data (name, email, dob, password)
     * @return success message
     */
    Map<String, String> signup(SignupRequest request);

    /**
     * Authenticate a student and return a JWT token.
     * @param request login credentials (email, password)
     * @return JWT token and user info
     */
    Map<String, String> login(LoginRequest request);
}