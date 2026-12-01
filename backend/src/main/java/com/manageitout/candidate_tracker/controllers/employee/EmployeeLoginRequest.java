package com.manageitout.candidate_tracker.controllers.employee;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmployeeLoginRequest(
		@NotBlank @Email @Size(max = 254) String email,
		@NotBlank String password) {

	@Override
	public String toString() {
		return "EmployeeLoginRequest[email=" + email + ", password=[REDACTED]]";
	}
}
