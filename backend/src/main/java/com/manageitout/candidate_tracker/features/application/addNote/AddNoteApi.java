package com.manageitout.candidate_tracker.features.application.addNote;

import com.manageitout.candidate_tracker.features.application.addNote.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications/{applicationId}/notes")
@Tag(name = "Application notes")
public interface AddNoteApi {

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Create an application note")
	ResponseEntity<NoteResponse> addNote(
		@PathVariable int applicationId,
		@RequestBody NoteRequest request,
		HttpServletRequest httpRequest
	);
	
}
