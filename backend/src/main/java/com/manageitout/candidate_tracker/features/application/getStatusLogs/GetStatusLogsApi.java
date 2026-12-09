package com.manageitout.candidate_tracker.features.application.getStatusLogs;

import com.manageitout.candidate_tracker.features.application.getStatusLogs.contracts.*;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications/{applicationId}")
@Tag(name = "Application status")
public interface GetStatusLogsApi {

	@GetMapping("/status-history")
	@Operation(summary = "List application status history")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Application status history returned"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
		@ApiResponse(responseCode = "404", description = "Application not found")
	})
	ResponseEntity<List<StatusLogResponse>> getStatusLogs(
		@PathVariable int applicationId,
		HttpServletRequest request
	);
	
}
