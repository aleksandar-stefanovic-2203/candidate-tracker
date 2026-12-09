package com.manageitout.candidate_tracker.features.application.updateStatus;

import com.manageitout.candidate_tracker.features.application.updateStatus.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.manageitout.candidate_tracker.common.models.Application;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications/{applicationId}")
@Tag(name = "Application status")
public interface UpdateStatusApi {

	@PatchMapping(path = "/status", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Update application status")
	ResponseEntity<Application> updateStatus(
		@PathVariable int applicationId,
		@RequestBody StatusRequest request,
		HttpServletRequest httpRequest
	);

}
