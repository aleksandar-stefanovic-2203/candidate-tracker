package com.manageitout.candidate_tracker.features.application.getCv;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications")
@Tag(name = "Applications")
public interface GetApplicationCvApi {

	@GetMapping("/{id}/cv")
	@Operation(summary = "Get an application CV")
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Application CV returned",
			content = @Content(
				mediaType = "application/pdf",
				schema = @Schema(type = "string", format = "binary")
			)
		),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
		@ApiResponse(responseCode = "404", description = "Application or CV not found")
	})
	ResponseEntity<byte[]> getApplicationCv(
		@PathVariable int id,
		@RequestParam(defaultValue = "false") boolean download,
		HttpServletRequest request
	);
	
}
