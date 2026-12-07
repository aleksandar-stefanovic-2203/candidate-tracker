package com.manageitout.candidate_tracker.controllers.application;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "A note about a candidate application.")
public record ApplicationNoteRequest(
		@NotBlank
		@Size(max = 1000)
		@Schema(description = "Note message.", example = "Zakazan razgovor sledeće nedelje.")
		String message) {
}
