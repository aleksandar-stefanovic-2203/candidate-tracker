package com.manageitout.candidate_tracker.controllers.job;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.manageitout.candidate_tracker.models.JobPosition;

@RequestMapping("/api/positions")
@Tag(name = "Job positions", description = "Available job-position endpoints")
public interface JobPositionControllerApi {

	@GetMapping
	@Operation(summary = "List job positions", description = "Returns all positions, optionally filtered by active status.")
	@ApiResponses({
			@ApiResponse(
					responseCode = "200",
					description = "Job positions returned",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = JobPosition.class))))
	})
	List<JobPosition> getPositions(
			@Parameter(description = "Filter by active status; omit to return both active and inactive positions.")
			@RequestParam(required = false) Boolean active);

	@PatchMapping(path = "/{id}/active", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Update a position's active status", description = "Updates a position's availability.")
	@ApiResponses({
			@ApiResponse(
					responseCode = "200",
					description = "Job position updated",
					content = @Content(schema = @Schema(implementation = JobPosition.class))),
			@ApiResponse(responseCode = "400", description = "The active status is missing"),
			@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
			@ApiResponse(responseCode = "404", description = "Job position was not found")
	})
	ResponseEntity<JobPosition> updateActiveStatus(
			@PathVariable int id,
			@Valid @RequestBody JobPositionActiveStatusRequest request,
			HttpServletRequest httpRequest);
}
