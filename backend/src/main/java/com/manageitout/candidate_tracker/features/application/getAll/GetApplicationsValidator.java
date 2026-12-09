package com.manageitout.candidate_tracker.features.application.getAll;

import java.util.Optional;
import org.springframework.stereotype.Component;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class GetApplicationsValidator {

		private final SessionVerification sessions;

		public GetApplicationsValidator(SessionVerification sessions) {
			this.sessions = sessions;
		}
		
		Optional<Employee> employee(HttpServletRequest request) {
			return sessions.verifyEmployeeSession(request);
		}
	
}
