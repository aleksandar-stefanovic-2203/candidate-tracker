package com.manageitout.candidate_tracker.controllers.application;

import java.time.OffsetDateTime;

import com.manageitout.candidate_tracker.models.Note;

public record ApplicationNoteResponse(
		Integer id,
		String message,
		OffsetDateTime createdAt,
		Integer employeeId,
		String employeeName) {

	public static ApplicationNoteResponse from(Note note) {
		return new ApplicationNoteResponse(
				note.getId(),
				note.getMessage(),
				note.getCreatedAt(),
				note.getEmployee().getId(),
				note.getEmployee().getName());
	}
}
