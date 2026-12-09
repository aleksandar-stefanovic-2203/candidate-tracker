package com.manageitout.candidate_tracker.features.position.rename;

import com.manageitout.candidate_tracker.features.position.rename.contracts.*;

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
public interface RenamePositionApi {

	@PatchMapping(path = "/{id}/title", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Rename a job position")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Position renamed"),
		@ApiResponse(responseCode = "400", description = "Invalid position title"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
		@ApiResponse(responseCode = "404", description = "Position not found"),
		@ApiResponse(responseCode = "409", description = "A position with this title already exists")
	})
	ResponseEntity<JobPosition> renamePosition(
		@PathVariable int id,
		@RequestBody TitleRequest request,
		HttpServletRequest httpRequest
	);

}
