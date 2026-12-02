package com.manageitout.candidate_tracker.controllers.employee;

import java.util.UUID;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.models.Employee;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class EmployeeController implements EmployeeControllerApi {

	private static final String EMPLOYEE_SESSION_KEY = "employeeId";
	private final EmployeeRepository employeeRepository;
	private final PasswordEncoder passwordEncoder;
	private final String dummyPasswordHash;

	public EmployeeController(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
		this.employeeRepository = employeeRepository;
		this.passwordEncoder = passwordEncoder;
		this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
	}

	@Override
	public ResponseEntity<EmployeeLoginResponse> login(
			EmployeeLoginRequest loginRequest,
			HttpServletRequest httpRequest) {
		Employee employee = employeeRepository.findFirstByEmailIgnoreCase(loginRequest.email()).orElse(null);
		String passwordHash = employee == null ? dummyPasswordHash : employee.getPasswordHash();
		boolean passwordMatches = passwordEncoder.matches(loginRequest.password(), passwordHash);
		if (employee == null || !passwordMatches || !employee.isActive()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		HttpSession oldSession = httpRequest.getSession(false);
		if (oldSession != null) {
			oldSession.invalidate();
		}
		HttpSession session = httpRequest.getSession(true);
		session.setAttribute(EMPLOYEE_SESSION_KEY, employee.getId());

		return ResponseEntity.ok(new EmployeeLoginResponse(employee.getId(), employee.getName(), employee.getEmail()));
	}

	@Override
	public ResponseEntity<EmployeeLoginResponse> currentEmployee(HttpServletRequest httpRequest) {
		HttpSession session = httpRequest.getSession(false);
		if (session == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		Object employeeId = session.getAttribute(EMPLOYEE_SESSION_KEY);
		if (!(employeeId instanceof Integer id)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		return employeeRepository.findById(id)
				.filter(employee -> employee != null && employee.isActive())
				.map(employee -> ResponseEntity.ok(
						new EmployeeLoginResponse(employee.getId(), employee.getName(), employee.getEmail())))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@Override
	public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
		HttpSession session = httpRequest.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		return ResponseEntity.noContent().build();
	}

	@Override
	public ResponseEntity<Void> changePassword(
			EmployeePasswordChangeRequest passwordChangeRequest,
			HttpServletRequest httpRequest) {
				
		// TODO: Refactor!!! ----------------------------------------
		HttpSession session = httpRequest.getSession(false);
		if (session == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		Object employeeId = session.getAttribute(EMPLOYEE_SESSION_KEY);
		if (!(employeeId instanceof Integer id)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		Employee employee = employeeRepository.findById(id)
				.filter(foundEmployee -> foundEmployee.isActive())
				.orElse(null);
		if (employee == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		// --------------------------------------------------------------------------

		if (passwordChangeRequest.newPassword().getBytes(StandardCharsets.UTF_8).length > 72
				|| !passwordEncoder.matches(passwordChangeRequest.currentPassword(), employee.getPasswordHash())) {
			return ResponseEntity.badRequest().build();
		}

		employee.setPasswordHash(passwordEncoder.encode(passwordChangeRequest.newPassword()));
		employeeRepository.save(employee);
		return ResponseEntity.noContent().build();
	}
}
