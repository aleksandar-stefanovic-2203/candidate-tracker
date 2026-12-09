package com.manageitout.candidate_tracker.features.addNote;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.dao.NoteRepository;
import com.manageitout.candidate_tracker.common.models.Application;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.models.Note;
import com.manageitout.candidate_tracker.features.addNote.contracts.*;

@Service
public class AddNoteService {
		private final ApplicationRepository applications;
		private final NoteRepository notes;
		public AddNoteService(ApplicationRepository applications, NoteRepository notes) {
			this.applications = applications;
			this.notes = notes;
		}
		Optional<Note> add(int applicationId, Employee employee, String message) {
			Optional<Application> application = applications.findById(applicationId);
			if (application.isEmpty()) return Optional.empty();
			Note note = new Note();
			note.setMessage(message);
			note.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
			note.setApplication(application.get());
			note.setEmployee(employee);
			return Optional.of(notes.save(note));
		}
	
}
