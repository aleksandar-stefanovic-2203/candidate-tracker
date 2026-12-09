package com.manageitout.candidate_tracker.features.position.rename.contracts;

import com.manageitout.candidate_tracker.common.models.JobPosition;

public record UpdateResult(Outcome outcome, JobPosition position) {
	
	public static UpdateResult updated(JobPosition p) {
		return new UpdateResult(Outcome.UPDATED, p);
	}
	
	public static UpdateResult conflict() {
		return new UpdateResult(Outcome.CONFLICT, null);
	}
	
	public static UpdateResult notFound() {
		return new UpdateResult(Outcome.NOT_FOUND, null);
	}
	
}
