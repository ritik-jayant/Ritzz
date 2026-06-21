package com.ritik;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * SignupRequest DTO - data received from frontend during user registration.
 */
@Data
public class SignupRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotNull(message = "Date of birth is required")
    private LocalDate dob;

    @NotBlank(message = "Password is required")
    private String password;

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public LocalDate getDob() {
		return dob;
	}

	public void setDob(LocalDate dob) {
		this.dob = dob;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public SignupRequest(@NotBlank(message = "Full name is required") String fullName,
			@NotBlank(message = "Email is required") @Email(message = "Please provide a valid email") String email,
			@NotNull(message = "Date of birth is required") LocalDate dob,
			@NotBlank(message = "Password is required") String password) {
		super();
		this.fullName = fullName;
		this.email = email;
		this.dob = dob;
		this.password = password;
	}
    
    
    
}
