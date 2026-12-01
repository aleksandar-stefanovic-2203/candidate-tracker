package com.manageitout.candidate_tracker.controllers.employee;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.models.Employee;

@RestController
public class EmployeeController implements EmployeeControllerApi {

	private final EmployeeRepository employeeRepository;
	private final PasswordEncoder passwordEncoder;
	private final String dummyPasswordHash;

	public EmployeeController(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
		this.employeeRepository = employeeRepository;
		this.passwordEncoder = passwordEncoder;
		this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
	}

	@Override
	public ResponseEntity<EmployeeLoginResponse> login(EmployeeLoginRequest request) {
		Employee employee = employeeRepository.findFirstByEmailIgnoreCase(request.email()).orElse(null);
		String passwordHash = employee == null ? dummyPasswordHash : employee.getPasswordHash();
		boolean passwordMatches = passwordEncoder.matches(request.password(), passwordHash);
		if (employee == null || !passwordMatches || !employee.isActive()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		return ResponseEntity.ok(new EmployeeLoginResponse(employee.getId(), employee.getName(), employee.getEmail()));
	}
}
