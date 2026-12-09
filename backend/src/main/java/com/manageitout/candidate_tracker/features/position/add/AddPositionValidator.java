package com.manageitout.candidate_tracker.features.position.add;

import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;
import com.manageitout.candidate_tracker.features.position.add.contracts.*;

@Component
public class AddPositionValidator {

	private final SessionVerification sessions;

	public AddPositionValidator(SessionVerification sessions) {
		this.sessions = sessions;
	}
	
	Optional<Employee> employee(HttpServletRequest request) {
		return sessions.verifyEmployeeSession(request);
	}
	
	String title(PositionRequest request) {
		if (request == null || request.title() == null || request.title().isBlank() || request.title().length() > 100)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid position title");
		
		return request.title().trim();
	}
	
}
