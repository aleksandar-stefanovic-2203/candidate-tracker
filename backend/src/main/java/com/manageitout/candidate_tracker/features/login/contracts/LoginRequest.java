package com.manageitout.candidate_tracker.features.login.contracts;


public record LoginRequest (
	String email,
	String password
) {
	@Override public String toString() { 
		return "LoginRequest[email=" + email + ", password=[REDACTED]]";
	}
}
