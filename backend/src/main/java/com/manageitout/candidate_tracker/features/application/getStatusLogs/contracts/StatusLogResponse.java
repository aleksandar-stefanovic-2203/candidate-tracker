package com.manageitout.candidate_tracker.features.application.getStatusLogs.contracts;

import java.time.OffsetDateTime;
import com.manageitout.candidate_tracker.common.models.ApplicationStatus;
import com.manageitout.candidate_tracker.common.models.ApplicationStatusLog;

public record StatusLogResponse(
	Integer id,
	ApplicationStatus oldStatus,
	ApplicationStatus newStatus,
	OffsetDateTime changedAt,
	Integer employeeId,
	String employeeName
) {
	
	public static StatusLogResponse from(ApplicationStatusLog log) {
		return new StatusLogResponse(
			log.getId(),
			log.getOldStatus(),
			log.getNewStatus(),
			log.getChangedAt(),
			log.getEmployee().getId(),
			log.getEmployee().getName()
		);
	}

}
