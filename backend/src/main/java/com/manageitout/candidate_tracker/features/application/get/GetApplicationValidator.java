package com.manageitout.candidate_tracker.features.application.get;

import java.util.Optional;
import org.springframework.stereotype.Component;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class GetApplicationValidator {

	private final SessionVerification sessions;

	public GetApplicationValidator(SessionVerification sessions) {
		this.sessions = sessions;
	}
	
	Optional<Employee> employee(HttpServletRequest request) {
		return sessions.verifyEmployeeSession(request);
	}

}
