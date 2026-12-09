package com.manageitout.candidate_tracker.features.application.submit;

import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RequestMapping("/api/applications")
@Tag(name = "Applications")
public interface SubmitApplicationApi {

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "Submit an application")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Application submitted"),
		@ApiResponse(responseCode = "400", description = "Invalid application details or consent timestamp"),
		@ApiResponse(responseCode = "404", description = "Selected position not found or inactive"),
		@ApiResponse(responseCode = "413", description = "CV exceeds the maximum file size"),
		@ApiResponse(responseCode = "415", description = "CV is not a PDF")
	})
	ResponseEntity<Map<String, Object>> submitApplication (
		@RequestPart("application") Map<String, Object> form,
		@RequestPart("cv") MultipartFile cv
	);

}
