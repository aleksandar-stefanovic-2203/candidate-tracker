package com.manageitout.candidate_tracker.controllers.employee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmployeePasswordChangeRequest(
		@NotBlank String currentPassword,
		@NotBlank @Size(min = 8, max = 72) String newPassword) {

	@Override
	public String toString() {
		return "EmployeePasswordChangeRequest[currentPassword=[REDACTED], newPassword=[REDACTED]]";
	}
}
