package com.manageitout.candidate_tracker.features.application.updateStatus;

import com.manageitout.candidate_tracker.features.application.updateStatus.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.manageitout.candidate_tracker.common.models.Application;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications/{applicationId}")
@Tag(name = "Application status")
public interface UpdateStatusApi {

	@PatchMapping(path = "/status", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Update application status")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Application status updated"),
		@ApiResponse(responseCode = "400", description = "Status is missing or invalid"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
		@ApiResponse(responseCode = "404", description = "Application not found")
	})
	ResponseEntity<Application> updateStatus(
		@PathVariable int applicationId,
		@RequestBody StatusRequest request,
		HttpServletRequest httpRequest
	);

}
