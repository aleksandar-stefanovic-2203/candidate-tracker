package com.manageitout.candidate_tracker.features.position.rename;

import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;
import com.manageitout.candidate_tracker.features.position.rename.contracts.*;

@Component
public class RenamePositionValidator {

	private final SessionVerification sessions;

	public RenamePositionValidator(SessionVerification sessions) {
		this.sessions = sessions;
	}
	
	Optional<Employee> employee(HttpServletRequest request) {
		return sessions.verifyEmployeeSession(request);
	}
	
	String title(TitleRequest request) {
		if (request == null || request.title() == null || request.title().isBlank() || request.title().length() > 100)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid position title");
		
		return request.title().trim();
	}
	
}
