package com.manageitout.candidate_tracker.controllers.application;

import com.manageitout.candidate_tracker.models.ApplicationStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Application status update.")
public record ApplicationStatusUpdateRequest(
		@NotNull
		@Schema(description = "New application status.", example = "ACCEPTED")
		ApplicationStatus status) {
}
