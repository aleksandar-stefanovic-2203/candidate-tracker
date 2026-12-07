package com.manageitout.candidate_tracker.controllers.employee;

import com.manageitout.candidate_tracker.security.PasswordPolicy;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmployeePasswordChangeRequest(
		@NotBlank String currentPassword,
		@NotBlank @Size(min = PasswordPolicy.MIN_LENGTH, max = PasswordPolicy.MAX_LENGTH) String newPassword) {

	@Override
	public String toString() {
		return "EmployeePasswordChangeRequest[currentPassword=[REDACTED], newPassword=[REDACTED]]";
	}
}
