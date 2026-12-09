package com.manageitout.candidate_tracker.features.position.updateActive;

import com.manageitout.candidate_tracker.features.position.updateActive.contracts.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.JobPosition;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class UpdatePositionActiveController implements UpdatePositionActiveApi {
	
	private final UpdatePositionActiveValidator validator;
	private final UpdatePositionActiveService service;
	
	public UpdatePositionActiveController(UpdatePositionActiveValidator validator, UpdatePositionActiveService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<JobPosition> updateActiveStatus(int id, ActiveRequest request, HttpServletRequest httpRequest) {
		if (validator.employee(httpRequest).isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		boolean active = validator.active(request);

		return service.update(id, active).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

}
