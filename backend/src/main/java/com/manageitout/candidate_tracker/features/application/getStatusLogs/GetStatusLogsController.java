package com.manageitout.candidate_tracker.features.application.getStatusLogs;

import com.manageitout.candidate_tracker.features.application.getStatusLogs.contracts.*;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class GetStatusLogsController implements GetStatusLogsApi {

	private final GetStatusLogsValidator validator;
	private final GetStatusLogsService service;

	public GetStatusLogsController(GetStatusLogsValidator validator, GetStatusLogsService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<List<StatusLogResponse>> getStatusLogs(int applicationId, HttpServletRequest request) {
		if (validator.employee(request).isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		return service.get(applicationId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

}
