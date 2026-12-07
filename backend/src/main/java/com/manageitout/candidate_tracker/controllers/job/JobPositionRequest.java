package com.manageitout.candidate_tracker.controllers.job;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "A job position title.")
public record JobPositionRequest(
		@NotBlank
		@Size(max = 100)
		@Schema(description = "Name of the job position.", example = "Software Engineer")
		String title) {
}
