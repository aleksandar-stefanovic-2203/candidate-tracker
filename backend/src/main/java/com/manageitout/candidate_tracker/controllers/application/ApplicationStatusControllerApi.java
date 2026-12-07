package com.manageitout.candidate_tracker.controllers.application;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.manageitout.candidate_tracker.models.Application;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RequestMapping("/api/applications/{applicationId}")
@Tag(name = "Application status", description = "Application status updates and history")
public interface ApplicationStatusControllerApi {

	@PatchMapping(path = "/status", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Update application status")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Status updated"),
			@ApiResponse(responseCode = "400", description = "Status is missing or invalid"),
			@ApiResponse(responseCode = "401", description = "Employee session is missing or invalid"),
			@ApiResponse(responseCode = "404", description = "Application was not found")
	})
	ResponseEntity<Application> updateStatus(
			@PathVariable int applicationId,
			@Valid @RequestBody ApplicationStatusUpdateRequest request,
			HttpServletRequest httpRequest);

	@GetMapping("/status-history")
	@Operation(summary = "List application status history")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Status history returned"),
			@ApiResponse(responseCode = "401", description = "Employee session is missing or invalid"),
			@ApiResponse(responseCode = "404", description = "Application was not found")
	})
	ResponseEntity<List<ApplicationStatusHistoryResponse>> getStatusHistory(
			@PathVariable int applicationId,
			HttpServletRequest httpRequest);
}
