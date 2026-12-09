package com.manageitout.candidate_tracker.features.addNote.contracts;

import com.manageitout.candidate_tracker.common.models.Note;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoteRequest(@NotBlank @Size(max = 1000)
			@Schema(description = "Note message.", example = "Zakazan razgovor sledeće nedelje.") String message) {}
