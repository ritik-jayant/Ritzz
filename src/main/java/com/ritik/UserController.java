package com.ritik;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * UserController - REST APIs for user profile management.
 *
 * Protected endpoints (JWT required):
 * GET  /api/user/profile         - Get current user's profile
 * PUT  /api/user/update-profile  - Update language and experience
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    

    public UserController(UserService userService) {
		super();
		this.userService = userService;
	}

	/**
     * GET /api/user/profile
     * Returns the logged-in student's profile data.
     *
     * Authentication object is injected by Spring Security (from JWT).
     * authentication.getName() gives us the email.
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, String>> getProfile(Authentication authentication) {
        try {
            String email = authentication.getName();
            Map<String, String> profile = userService.getUserProfile(email);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * PUT /api/user/update-profile
     * Save student's selected language and experience level.
     *
     * Request body: { language: "Java", experience: "Beginner" }
     */
    @PutMapping("/update-profile")
    public ResponseEntity<Map<String, String>> updateProfile(
            Authentication authentication,
            @RequestBody UpdateProfileRequest request) {
        try {
            String email = authentication.getName();
            Map<String, String> response = userService.updateProfile(email, request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}