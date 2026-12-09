package com.manageitout.candidate_tracker.features.position.updateActive;

import com.manageitout.candidate_tracker.features.position.updateActive.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/positions")
@Tag(name = "Job positions")
public interface UpdatePositionActiveApi {
	
	@PatchMapping(path = "/{id}/active", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Update a position's active status")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Position active status updated"),
		@ApiResponse(responseCode = "400", description = "Active status is missing"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
		@ApiResponse(responseCode = "404", description = "Position not found")
	})
	ResponseEntity<JobPosition> updateActiveStatus(
		@PathVariable int id,
		@RequestBody ActiveRequest request,
		HttpServletRequest httpRequest
	);

}
