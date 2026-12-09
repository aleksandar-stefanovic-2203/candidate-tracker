package com.manageitout.candidate_tracker.features.position.updateActive;

import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;
import com.manageitout.candidate_tracker.features.position.updateActive.contracts.*;

@Component
public class UpdatePositionActiveValidator {

	private final SessionVerification sessions;

	public UpdatePositionActiveValidator(SessionVerification sessions) {
		this.sessions = sessions;
	}
	
	Optional<Employee> employee(HttpServletRequest request) {
		return sessions.verifyEmployeeSession(request);
	}

	boolean active(ActiveRequest request) {
		if (request == null || request.active() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Active status is required");
		
		return request.active();
	}
	
}
