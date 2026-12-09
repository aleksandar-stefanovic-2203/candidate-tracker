package com.manageitout.candidate_tracker.features.employee.logout;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class LogoutController implements LogoutApi {

	private final LogoutValidator validator;
	private final LogoutService service;

	public LogoutController(LogoutValidator validator, LogoutService service) {
		this.validator = validator;
		this.service = service;
	}
	
	@Override
	public ResponseEntity<Void> logout(HttpServletRequest request) {
		HttpSession session = validator.currentSession(request);
		service.logout(session);
		return ResponseEntity.noContent().build();
	}

}
