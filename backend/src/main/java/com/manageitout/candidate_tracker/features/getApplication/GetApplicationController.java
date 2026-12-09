package com.manageitout.candidate_tracker.features.getApplication;



import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.Application;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class GetApplicationController implements GetApplicationApi {
	private final GetApplicationValidator validator;
	private final GetApplicationService service;
	public GetApplicationController(GetApplicationValidator validator, GetApplicationService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<Application> getApplication(@PathVariable int id, HttpServletRequest request) {
		if (validator.employee(request).isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		return service.getApplication(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}








}
