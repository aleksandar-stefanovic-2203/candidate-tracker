package com.manageitout.candidate_tracker.features.changePassword.contracts;


public record PasswordChangeRequest (
	String currentPassword,
	String newPassword
) {
	@Override public String toString() {
		return "PasswordChangeRequest[currentPassword=[REDACTED], newPassword=[REDACTED]]";
	}
}
