package com.manageitout.candidate_tracker.features.application.addNote.contracts;

import java.time.OffsetDateTime;
import com.manageitout.candidate_tracker.common.models.Note;

public record NoteResponse (
	Integer id,
	String message,
	OffsetDateTime createdAt,
	Integer employeeId,
	String employeeName
) {
	public static NoteResponse from(Note note) {
		return new NoteResponse(note.getId(), note.getMessage(), note.getCreatedAt(),
				note.getEmployee().getId(), note.getEmployee().getName());
	}
}
