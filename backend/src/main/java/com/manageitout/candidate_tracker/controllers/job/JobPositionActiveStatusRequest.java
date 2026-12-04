package com.manageitout.candidate_tracker.controllers.job;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Active status update for a job position.")
public record JobPositionActiveStatusRequest(
		@NotNull
		@Schema(description = "Whether the job position is active.", example = "true")
		Boolean active) {
}
