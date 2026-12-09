package com.manageitout.candidate_tracker.features.application.getNotes;

import com.manageitout.candidate_tracker.features.application.getNotes.contracts.*;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications/{applicationId}/notes")
@Tag(name = "Application notes")
public interface GetNotesApi {

	@GetMapping
	@Operation(summary = "List application notes")
	ResponseEntity<List<NoteResponse>> getNotes(
		@PathVariable int applicationId,
		HttpServletRequest request
	);

}
