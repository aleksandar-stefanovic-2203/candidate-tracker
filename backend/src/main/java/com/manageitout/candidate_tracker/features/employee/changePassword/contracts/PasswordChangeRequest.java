package com.manageitout.candidate_tracker.features.employee.changePassword.contracts;


public record PasswordChangeRequest (
	String currentPassword,
	String newPassword
) {
	@Override public String toString() {
		return "PasswordChangeRequest[currentPassword=[REDACTED], newPassword=[REDACTED]]";
	}
}
