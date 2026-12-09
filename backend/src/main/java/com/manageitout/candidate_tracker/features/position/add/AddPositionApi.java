package com.manageitout.candidate_tracker.features.position.add;

import com.manageitout.candidate_tracker.features.position.add.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/positions")
@Tag(name = "Job positions")
public interface AddPositionApi {

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a job position")
	ResponseEntity<JobPosition> addPosition(
		@RequestBody PositionRequest request,
		HttpServletRequest httpRequest
	);

}
