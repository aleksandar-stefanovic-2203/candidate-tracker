package com.manageitout.candidate_tracker.features.position.rename;

import com.manageitout.candidate_tracker.features.position.rename.contracts.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.JobPosition;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class RenamePositionController implements RenamePositionApi {

	private final RenamePositionValidator validator;
	private final RenamePositionService service;

	public RenamePositionController(RenamePositionValidator validator, RenamePositionService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<JobPosition> renamePosition(int id, TitleRequest request, HttpServletRequest httpRequest) {
		if (validator.employee(httpRequest).isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		String title = validator.title(request);
		UpdateResult result = service.rename(id, title);
		
		return switch (result.outcome()) {
			case NOT_FOUND -> ResponseEntity.notFound().build();
			case CONFLICT -> ResponseEntity.status(HttpStatus.CONFLICT).build();
			case UPDATED -> ResponseEntity.ok(result.position());
		};
	}

}
