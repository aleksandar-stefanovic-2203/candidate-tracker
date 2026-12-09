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
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/positions")
@Tag(name = "Job positions")
public interface RenamePositionApi {

	@PatchMapping(path = "/{id}/title", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Rename a job position")
	ResponseEntity<JobPosition> renamePosition(
		@PathVariable int id,
		@RequestBody TitleRequest request,
		HttpServletRequest httpRequest
	);

}
