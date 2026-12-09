package com.manageitout.candidate_tracker.features.submitApplication.contracts;

import java.time.OffsetDateTime;

public record ApplicationSubmission (
	String name,
	String email,
	String phone,
	String recommendation,
	String message,
	OffsetDateTime consentGivenAt,
	Integer jobPositionId,
	String originalFilename,
	byte[] cv,
	long cvSize
) {}
