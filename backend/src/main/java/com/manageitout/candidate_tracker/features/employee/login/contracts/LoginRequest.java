package com.manageitout.candidate_tracker.features.employee.login.contracts;


public record LoginRequest (
	String email,
	String password
) {
	@Override public String toString() { 
		return "LoginRequest[email=" + email + ", password=[REDACTED]]";
	}
}
