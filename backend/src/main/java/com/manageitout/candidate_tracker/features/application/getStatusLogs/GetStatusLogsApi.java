package com.manageitout.candidate_tracker.features.application.getStatusLogs;

import com.manageitout.candidate_tracker.features.application.getStatusLogs.contracts.*;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications/{applicationId}")
@Tag(name = "Application status")
public interface GetStatusLogsApi {

	@GetMapping("/status-history")
	@Operation(summary = "List application status history")
	ResponseEntity<List<StatusLogResponse>> getStatusLogs(
		@PathVariable int applicationId,
		HttpServletRequest request
	);
	
}
