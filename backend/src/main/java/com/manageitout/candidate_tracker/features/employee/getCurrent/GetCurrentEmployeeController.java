package com.manageitout.candidate_tracker.features.employee.getCurrent;

import com.manageitout.candidate_tracker.features.employee.getCurrent.contracts.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class GetCurrentEmployeeController implements GetCurrentEmployeeApi {

	private final GetCurrentEmployeeValidator validator;
	private final GetCurrentEmployeeService service;

	public GetCurrentEmployeeController(GetCurrentEmployeeValidator validator, GetCurrentEmployeeService service) {
		this.validator = validator;
		this.service = service;
	}
	
	@Override
	public ResponseEntity<EmployeeProfile> currentEmployee(HttpServletRequest request) {
		return validator.employee(request).map(service::profile)
				.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

}
