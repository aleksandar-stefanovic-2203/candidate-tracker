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
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RequestMapping("/api/applications/{applicationId}/notes")
@Tag(name = "Application notes")
public interface AddNoteApi {

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Create an application note")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Note created"),
		@ApiResponse(responseCode = "400", description = "Invalid note request"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
		@ApiResponse(responseCode = "404", description = "Application not found")
	})
	ResponseEntity<NoteResponse> addNote(
		@PathVariable int applicationId,
		@RequestBody NoteRequest request,
		HttpServletRequest httpRequest
	);
	
}
