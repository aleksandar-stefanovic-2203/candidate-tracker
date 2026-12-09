package com.manageitout.candidate_tracker.features.getApplications;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.Application;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class GetApplicationsController implements GetApplicationsApi {
	private final GetApplicationsValidator validator;
	private final GetApplicationsService service;

	public GetApplicationsController(GetApplicationsValidator validator, GetApplicationsService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<List<Application>> getApplications(HttpServletRequest request) {
		if (validator.employee(request).isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok(service.getApplications());
	}








}
