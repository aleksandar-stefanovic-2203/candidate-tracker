package com.manageitout.candidate_tracker.features.employee.changePassword;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.PasswordPolicy;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;
import com.manageitout.candidate_tracker.features.employee.changePassword.contracts.*;

@Component
public class ChangePasswordValidator {

	private final SessionVerification sessions;

	public ChangePasswordValidator(SessionVerification sessions) {
		this.sessions = sessions;
	}
	
	Optional<Employee> employee(HttpServletRequest request) {
		return sessions.verifyEmployeeSession(request);
	}
	
	PasswordChangeRequest validate(PasswordChangeRequest request) {
		if (request == null || request.currentPassword() == null || request.currentPassword().isBlank()
				|| request.newPassword() == null || request.newPassword().isBlank()
				|| request.newPassword().length() < PasswordPolicy.MIN_LENGTH
				|| request.newPassword().getBytes(StandardCharsets.UTF_8).length > PasswordPolicy.MAX_LENGTH) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password change request");
		}
		
		return request;
	}
	
}
