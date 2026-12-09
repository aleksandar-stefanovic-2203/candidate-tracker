package com.manageitout.candidate_tracker.features.position.add;

import com.manageitout.candidate_tracker.features.position.add.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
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
public interface AddPositionApi {

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a job position")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Position created"),
		@ApiResponse(responseCode = "400", description = "Invalid position title"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
		@ApiResponse(responseCode = "409", description = "A position with this title already exists")
	})
	ResponseEntity<JobPosition> addPosition(
		@RequestBody PositionRequest request,
		HttpServletRequest httpRequest
	);

}
