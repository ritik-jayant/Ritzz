package com.ritik;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * CustomUserDetailsService - Bridges our User entity with Spring Security.
 *
 * Spring Security calls loadUserByUsername() to fetch user details
 * during authentication. Here "username" means email for Ritzz.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    

    public CustomUserDetailsService(UserRepository userRepository) {
		super();
		this.userRepository = userRepository;
	}


	/**
     * Load a user by email from the database.
     * Spring Security uses this during login to verify credentials.
     *
     * @param email The email entered during login
     * @return UserDetails object for Spring Security
     * @throws UsernameNotFoundException if email not found in DB
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Find user by email in database
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email
                ));

        // Wrap our User in Spring Security's UserDetails format
        // - Username = email
        // - Password = BCrypt hashed password
        // - Authorities = empty list (no roles needed for this project)
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                new ArrayList<>()
        );
    }
}
