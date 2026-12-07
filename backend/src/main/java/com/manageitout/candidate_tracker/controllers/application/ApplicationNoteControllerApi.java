package com.manageitout.candidate_tracker.controllers.application;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RequestMapping("/api/applications/{applicationId}/notes")
@Tag(name = "Application notes", description = "Employee notes for candidate applications")
public interface ApplicationNoteControllerApi {

	@GetMapping
	@Operation(summary = "List application notes")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Notes returned"),
			@ApiResponse(responseCode = "401", description = "Employee session is missing or invalid"),
			@ApiResponse(responseCode = "404", description = "Application was not found")
	})
	ResponseEntity<List<ApplicationNoteResponse>> getNotes(
			@PathVariable int applicationId,
			HttpServletRequest httpRequest);

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Create an application note")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Note created"),
			@ApiResponse(responseCode = "400", description = "Note message is missing or invalid"),
			@ApiResponse(responseCode = "401", description = "Employee session is missing or invalid"),
			@ApiResponse(responseCode = "404", description = "Application was not found")
	})
	ResponseEntity<ApplicationNoteResponse> createNote(
			@PathVariable int applicationId,
			@Valid @RequestBody ApplicationNoteRequest request,
			HttpServletRequest httpRequest);
}
