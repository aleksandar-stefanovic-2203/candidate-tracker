package com.manageitout.candidate_tracker.features.application.addNote;

import com.manageitout.candidate_tracker.features.application.addNote.contracts.*;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.Employee;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class AddNoteController implements AddNoteApi {

	private final AddNoteValidator validator;
	private final AddNoteService service;

	public AddNoteController(AddNoteValidator validator, AddNoteService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<NoteResponse> addNote(int applicationId, NoteRequest request, HttpServletRequest httpRequest) {
		Optional<Employee> employee = validator.employee(httpRequest);
		if (employee.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		NoteRequest validated = validator.validate(request);
		return service.add(applicationId, employee.get(), validated.message())
				.map(note -> ResponseEntity.status(HttpStatus.CREATED).body(NoteResponse.from(note)))
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

}
