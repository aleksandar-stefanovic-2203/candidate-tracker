package com.manageitout.candidate_tracker.features.application.getAll;


import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.manageitout.candidate_tracker.common.models.Application;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications")
@Tag(name = "Applications")
public interface GetApplicationsApi {

	@GetMapping
	@Operation(summary = "List applications")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Applications returned"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive")
	})
	ResponseEntity<List<Application>> getApplications(HttpServletRequest request);

}
