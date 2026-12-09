package com.manageitout.candidate_tracker.features.employee.login;

import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.features.employee.login.contracts.*;

@Component
public class LoginValidator {

	private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
	
	public LoginValidator() {}
	
	LoginRequest validate(LoginRequest request) {
		if (request == null || request.email() == null || request.email().isBlank()
				|| request.email().length() > 254 || !EMAIL.matcher(request.email()).matches()
				|| request.password() == null || request.password().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid login request");
		}
		
		return request;
	}
	
}
