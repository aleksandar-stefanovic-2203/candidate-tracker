package com.manageitout.candidate_tracker.features.application.getNotes;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.dao.NoteRepository;
import com.manageitout.candidate_tracker.features.application.getNotes.contracts.*;

@Service
public class GetNotesService {

	private final ApplicationRepository applications;
	private final NoteRepository notes;

	public GetNotesService(ApplicationRepository applications, NoteRepository notes) {
		this.applications = applications;
		this.notes = notes;
	}

	Optional<List<NoteResponse>> get(int applicationId) {
		if (applications.findById(applicationId).isEmpty()) return Optional.empty();
		
		return Optional.of(notes.findByApplicationId(applicationId).stream().map(NoteResponse::from).toList());
	}
	
}
