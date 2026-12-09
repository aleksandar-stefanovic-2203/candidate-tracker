package com.manageitout.candidate_tracker.features.employee.login;

import com.manageitout.candidate_tracker.features.employee.login.contracts.*;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.Employee;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class LoginController implements LoginApi {

	private final LoginValidator validator;
	private final LoginService service;

	public LoginController(LoginValidator validator, LoginService service) {
		this.validator = validator;
		this.service = service;
	}
	
	@Override
	public ResponseEntity<EmployeeProfile> login(LoginRequest request, HttpServletRequest httpRequest) {
		LoginRequest valid = validator.validate(request);

		Optional<Employee> employee = service.login(valid);
		if (employee.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		// TODO: move to service?
		HttpSession previous = httpRequest.getSession(false);
		if (previous != null) previous.invalidate();
		httpRequest.getSession(true).setAttribute("employeeId", employee.get().getId());
		// ----------------------

		Employee result = employee.get();
		return ResponseEntity.ok(new EmployeeProfile(result.getId(), result.getName(), result.getEmail()));
	}

}
