package com.manageitout.candidate_tracker.controllers.application;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.dao.ApplicationStatusLogRepository;
import com.manageitout.candidate_tracker.models.Application;
import com.manageitout.candidate_tracker.models.ApplicationStatusLog;
import com.manageitout.candidate_tracker.security.SessionVerification;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class ApplicationStatusController implements ApplicationStatusControllerApi {

	private final ApplicationRepository applicationRepository;
	private final ApplicationStatusLogRepository statusLogRepository;
	private final SessionVerification sessionVerification;

	public ApplicationStatusController(
			ApplicationRepository applicationRepository,
			ApplicationStatusLogRepository statusLogRepository,
			SessionVerification sessionVerification) {
		this.applicationRepository = applicationRepository;
		this.statusLogRepository = statusLogRepository;
		this.sessionVerification = sessionVerification;
	}

	@Override
	@Transactional
	public ResponseEntity<Application> updateStatus(
			int applicationId,
			ApplicationStatusUpdateRequest request,
			HttpServletRequest httpRequest) {
		var employee = sessionVerification.verifyEmployeeSession(httpRequest);
		if (employee.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		var application = applicationRepository.findById(applicationId);
		if (application.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Application updated = application.get();
		if (updated.getStatus() != request.status()) {
			ApplicationStatusLog log = new ApplicationStatusLog();
			log.setOldStatus(updated.getStatus());
			log.setNewStatus(request.status());
			log.setChangedAt(OffsetDateTime.now(ZoneOffset.UTC));
			log.setApplication(updated);
			log.setEmployee(employee.get());

			updated.setStatus(request.status());
			applicationRepository.save(updated);
			statusLogRepository.save(log);
		}

		return ResponseEntity.ok(updated);
	}

	@Override
	public ResponseEntity<List<ApplicationStatusHistoryResponse>> getStatusHistory(
			int applicationId,
			HttpServletRequest httpRequest) {
		var employee = sessionVerification.verifyEmployeeSession(httpRequest);
		if (employee.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (applicationRepository.findById(applicationId).isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		List<ApplicationStatusHistoryResponse> history = statusLogRepository
				.findByApplicationId(applicationId)
				.stream()
				.map(ApplicationStatusHistoryResponse::from)
				.toList();
		return ResponseEntity.ok(history);
	}
}
