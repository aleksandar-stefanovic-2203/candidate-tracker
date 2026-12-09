package com.manageitout.candidate_tracker.features.position.get;


import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RequestMapping("/api/positions")
@Tag(name = "Job positions")
public interface GetJobPositionsApi {

	@GetMapping
	@Operation(summary = "List job positions")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Job positions returned"),
		@ApiResponse(responseCode = "400", description = "Invalid active query parameter")
	})
	List<JobPosition> getPositions(@RequestParam(required = false) Boolean active);

}
