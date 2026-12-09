package com.manageitout.candidate_tracker.features.position.add;

import com.manageitout.candidate_tracker.features.position.add.contracts.*;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.models.JobPosition;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class AddPositionController implements AddPositionApi {

	private final AddPositionValidator validator;
	private final AddPositionService service;

	public AddPositionController(AddPositionValidator validator, AddPositionService service) {
		this.validator = validator;
		this.service = service;
	}
	
	@Override
	public ResponseEntity<JobPosition> addPosition(PositionRequest request, HttpServletRequest httpRequest) {
		Optional<Employee> employee = validator.employee(httpRequest);
		if (employee.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		String title = validator.title(request);
		return service.add(title).map(position -> ResponseEntity.status(HttpStatus.CREATED).body(position))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
	}

}
