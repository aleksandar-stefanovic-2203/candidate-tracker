package com.manageitout.candidate_tracker.controllers.application;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.dao.NoteRepository;
import com.manageitout.candidate_tracker.models.Note;
import com.manageitout.candidate_tracker.security.SessionVerification;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
public class ApplicationNoteController implements ApplicationNoteControllerApi {

	private final ApplicationRepository applicationRepository;
	private final NoteRepository noteRepository;
	private final SessionVerification sessionVerification;

	public ApplicationNoteController(
			ApplicationRepository applicationRepository,
			NoteRepository noteRepository,
			SessionVerification sessionVerification) {
		this.applicationRepository = applicationRepository;
		this.noteRepository = noteRepository;
		this.sessionVerification = sessionVerification;
	}

	@Override
	public ResponseEntity<List<ApplicationNoteResponse>> getNotes(int applicationId, HttpServletRequest httpRequest) {
		var employee = sessionVerification.verifyEmployeeSession(httpRequest);
		if (employee.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (applicationRepository.findById(applicationId).isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		List<ApplicationNoteResponse> notes = noteRepository
				.findByApplicationId(applicationId)
				.stream()
				.map(ApplicationNoteResponse::from)
				.toList();
		return ResponseEntity.ok(notes);
	}

	@Override
	public ResponseEntity<ApplicationNoteResponse> createNote(
			int applicationId,
			@Valid ApplicationNoteRequest request,
			HttpServletRequest httpRequest) {
		var employee = sessionVerification.verifyEmployeeSession(httpRequest);
		if (employee.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		var application = applicationRepository.findById(applicationId);
		if (application.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Note note = new Note();
		note.setMessage(request.message().trim());
		note.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
		note.setApplication(application.get());
		note.setEmployee(employee.get());
		Note saved = noteRepository.save(note);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApplicationNoteResponse.from(saved));
	}
}
