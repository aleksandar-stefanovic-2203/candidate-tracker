package com.manageitout.candidate_tracker.features.application.updateStatus;

import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.common.models.ApplicationStatus;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;
import com.manageitout.candidate_tracker.features.application.updateStatus.contracts.*;

@Component
public class UpdateStatusValidator {

		private final SessionVerification sessions;

		public UpdateStatusValidator(SessionVerification sessions) {
			this.sessions = sessions;
		}
		
		Optional<Employee> employee(HttpServletRequest request) {
			return sessions.verifyEmployeeSession(request);
		}
		
		ApplicationStatus validate(StatusRequest request) {
			if (request == null || request.status() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
			}
			
			return request.status();
		}
	
}
