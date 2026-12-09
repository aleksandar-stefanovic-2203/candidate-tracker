package com.manageitout.candidate_tracker.features.application.getNotes;

import com.manageitout.candidate_tracker.features.application.getNotes.contracts.*;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;


import jakarta.servlet.http.HttpServletRequest;

@RestController
public class GetNotesController implements GetNotesApi {

	private final GetNotesValidator validator;
	private final GetNotesService service;

	public GetNotesController(GetNotesValidator validator, GetNotesService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<List<NoteResponse>> getNotes(int applicationId, HttpServletRequest request) {
		if (validator.employee(request).isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		return service.get(applicationId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

}
