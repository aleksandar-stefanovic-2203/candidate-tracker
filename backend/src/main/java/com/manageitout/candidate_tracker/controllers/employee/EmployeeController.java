package com.manageitout.candidate_tracker.controllers.employee;

import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.models.Employee;
import com.manageitout.candidate_tracker.security.PasswordPolicy;
import com.manageitout.candidate_tracker.security.SessionVerification;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class EmployeeController implements EmployeeControllerApi {

	private final EmployeeRepository employeeRepository;
	private final PasswordEncoder passwordEncoder;
	private final SessionVerification sessionVerification;
	private final String dummyPasswordHash;

	public EmployeeController(
			EmployeeRepository employeeRepository,
			PasswordEncoder passwordEncoder,
			SessionVerification sessionVerification) {
		this.employeeRepository = employeeRepository;
		this.passwordEncoder = passwordEncoder;
		this.sessionVerification = sessionVerification;
		this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
	}

	// TODO: Refactor!!!
	@Override
	public ResponseEntity<EmployeeLoginResponse> login(
			EmployeeLoginRequest loginRequest,
			HttpServletRequest httpRequest) {
		Employee employee = employeeRepository.findFirstByEmailIgnoreCase(loginRequest.email()).orElse(null);
		String passwordHash = employee == null ? dummyPasswordHash : employee.getPasswordHash();
		boolean passwordMatches = passwordEncoder.matches(loginRequest.password(), passwordHash);
		OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

		if (employee == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (employee.getLockedUntil() != null && employee.getLockedUntil().isAfter(now)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (employee.getLockedUntil() != null) {
			employee.setLockedUntil(null);
			employee.setFailedLoginAttempts(0);
			employeeRepository.save(employee);
		}
		if (!passwordMatches || !employee.isActive()) {
			if (employee.isActive()) {
				int failedAttempts = employee.getFailedLoginAttempts() + 1;
				employee.setFailedLoginAttempts(failedAttempts);
				if (failedAttempts >= 5) {
					employee.setLockedUntil(now.plusMinutes(15));
					employee.setFailedLoginAttempts(0);
				}
				employeeRepository.save(employee);
			}
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		if (employee.getFailedLoginAttempts() != 0 || employee.getLockedUntil() != null) {
			employee.setFailedLoginAttempts(0);
			employee.setLockedUntil(null);
			employeeRepository.save(employee);
		}

		HttpSession oldSession = httpRequest.getSession(false);
		if (oldSession != null) {
			oldSession.invalidate();
		}
		HttpSession session = httpRequest.getSession(true);
		session.setAttribute(SessionVerification.EMPLOYEE_SESSION_KEY, employee.getId());

		return ResponseEntity.ok(new EmployeeLoginResponse(employee.getId(), employee.getName(), employee.getEmail()));
	}

	@Override
	public ResponseEntity<EmployeeLoginResponse> currentEmployee(HttpServletRequest httpRequest) {
		return sessionVerification.verifyEmployeeSession(httpRequest)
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
		Employee employee = sessionVerification.verifyEmployeeSession(httpRequest).orElse(null);
		if (employee == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		if (passwordChangeRequest.newPassword().length() < PasswordPolicy.MIN_LENGTH
				|| passwordChangeRequest.newPassword().getBytes(StandardCharsets.UTF_8).length > PasswordPolicy.MAX_LENGTH
				|| !passwordEncoder.matches(passwordChangeRequest.currentPassword(), employee.getPasswordHash())) {
			return ResponseEntity.badRequest().build();
		}

		employee.setPasswordHash(passwordEncoder.encode(passwordChangeRequest.newPassword()));
		employeeRepository.save(employee);
		return ResponseEntity.noContent().build();
	}
}
