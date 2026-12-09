package com.manageitout.candidate_tracker.features.application.updateStatus;

import com.manageitout.candidate_tracker.features.application.updateStatus.contracts.*;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.Application;
import com.manageitout.candidate_tracker.common.models.ApplicationStatus;
import com.manageitout.candidate_tracker.common.models.Employee;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class UpdateStatusController implements UpdateStatusApi {

	private final UpdateStatusValidator validator;
	private final UpdateStatusService service;

	public UpdateStatusController(UpdateStatusValidator validator, UpdateStatusService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<Application> updateStatus(int applicationId, StatusRequest request, HttpServletRequest httpRequest) {
		Optional<Employee> employee = validator.employee(httpRequest);
		if (employee.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		ApplicationStatus status = validator.validate(request);
		return service.update(applicationId, employee.get(), status)
				.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

}
