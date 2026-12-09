package com.manageitout.candidate_tracker.features.employee.getCurrent;

import java.util.Optional;
import org.springframework.stereotype.Component;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class GetCurrentEmployeeValidator {

	private final SessionVerification sessions;

	public GetCurrentEmployeeValidator(SessionVerification sessions) {
		this.sessions = sessions;
	}
	
	Optional<Employee> employee(HttpServletRequest request) {
		return sessions.verifyEmployeeSession(request);
	}
	
}
