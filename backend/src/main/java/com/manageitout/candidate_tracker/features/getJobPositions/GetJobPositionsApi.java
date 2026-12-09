package com.manageitout.candidate_tracker.features.getJobPositions;


import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RequestMapping("/api/positions")
@Tag(name = "Job positions")
public interface GetJobPositionsApi {

	@GetMapping
	@Operation(summary = "List job positions")
	List<JobPosition> getPositions(@RequestParam(required = false) Boolean active);

}
