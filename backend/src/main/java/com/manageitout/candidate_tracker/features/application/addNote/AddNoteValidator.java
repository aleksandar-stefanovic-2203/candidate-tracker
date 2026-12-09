package com.manageitout.candidate_tracker.features.application.addNote;

import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import jakarta.servlet.http.HttpServletRequest;
import com.manageitout.candidate_tracker.features.application.addNote.contracts.*;

@Component
public class AddNoteValidator {

		private final SessionVerification sessions;

		public AddNoteValidator(SessionVerification sessions) {
			this.sessions = sessions;
		}
		
		Optional<Employee> employee(HttpServletRequest request) {
			return sessions.verifyEmployeeSession(request);
		}

		NoteRequest validate(NoteRequest request) {
			if (request == null || request.message() == null || request.message().isBlank()
					|| request.message().length() > 1000) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid note message");
			}
			
			return new NoteRequest(request.message().trim());
		}
	
}
