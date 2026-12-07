package com.manageitout.candidate_tracker.controllers.application;

import java.time.OffsetDateTime;

import com.manageitout.candidate_tracker.models.ApplicationStatus;
import com.manageitout.candidate_tracker.models.ApplicationStatusLog;

public record ApplicationStatusHistoryResponse(
		Integer id,
		ApplicationStatus oldStatus,
		ApplicationStatus newStatus,
		OffsetDateTime changedAt,
		Integer employeeId,
		String employeeName) {

	public static ApplicationStatusHistoryResponse from(ApplicationStatusLog log) {
		return new ApplicationStatusHistoryResponse(
				log.getId(),
				log.getOldStatus(),
				log.getNewStatus(),
				log.getChangedAt(),
				log.getEmployee().getId(),
				log.getEmployee().getName());
	}
}
