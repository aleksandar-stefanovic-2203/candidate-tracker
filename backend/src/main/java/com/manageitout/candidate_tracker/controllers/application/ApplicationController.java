package com.manageitout.candidate_tracker.controllers.application;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.manageitout.candidate_tracker.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.dao.CVRepository;
import com.manageitout.candidate_tracker.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.models.Application;
import com.manageitout.candidate_tracker.models.ApplicationStatus;
import com.manageitout.candidate_tracker.verification.ApplicationVerification;
import com.manageitout.candidate_tracker.verification.ApplicationVerification.VerifiedApplication;
import com.manageitout.candidate_tracker.verification.ApplicationVerification.VerifiedCv;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class ApplicationController implements ApplicationControllerApi {

	private static final String EMPLOYEE_SESSION_KEY = "employeeId";
	private final ApplicationRepository applicationRepository;
	private final EmployeeRepository employeeRepository;
	private final ApplicationVerification applicationVerification;
	private final CVRepository cvRepository;

	public ApplicationController(
			ApplicationRepository applicationRepository,
			EmployeeRepository employeeRepository,
			ApplicationVerification applicationVerification,
			CVRepository cvRepository) {
		this.applicationRepository = applicationRepository;
		this.employeeRepository = employeeRepository;
		this.applicationVerification = applicationVerification;
		this.cvRepository = cvRepository;
	}

	@Override
	public ResponseEntity<List<Application>> getApplications(HttpServletRequest httpRequest) {
		// TODO: refactor!!!
		HttpSession session = httpRequest.getSession(false);
		if (session == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		Object employeeId = session.getAttribute(EMPLOYEE_SESSION_KEY);
		if (!(employeeId instanceof Integer id)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		return employeeRepository.findById(id)
				.filter(employee -> employee != null && employee.isActive())
				.map(employee -> ResponseEntity.ok(applicationRepository.findAll()))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@Override
	public ResponseEntity<Map<String, Object>> submitApplication(
			Map<String, Object> form,
			MultipartFile cv) {
		VerifiedApplication verifiedApplication = applicationVerification.verifyApplication(form);
		VerifiedCv verifiedCv = applicationVerification.verifyCv(cv);
		String storedFilename = cvRepository.store(verifiedCv.contents());

		Application application = new Application();
		application.setName(verifiedApplication.name());
		application.setEmail(verifiedApplication.email());
		application.setPhoneNumber(verifiedApplication.phoneNumber());
		application.setJobPosition(verifiedApplication.jobPosition());
		application.setRecommendation(verifiedApplication.recommendation());
		application.setCvOriginalName(verifiedCv.originalFilename());
		application.setCvStoredName(storedFilename);
		application.setCvSizeBytes(verifiedCv.sizeBytes());
		application.setMessage(verifiedApplication.message());
		application.setConsentGivenAt(verifiedApplication.consentGivenAt());
		application.setReceivedAt(OffsetDateTime.now(ZoneOffset.UTC));
		application.setStatus(ApplicationStatus.NEW);

		Application saved;
		try {
			saved = applicationRepository.save(application);
		} catch (RuntimeException exception) {
			try {
				cvRepository.delete(storedFilename);
			} catch (IOException cleanupException) {
				exception.addSuppressed(cleanupException);
			}
			throw exception;
		}

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(Map.of(
						"id", saved.getId(),
						"status", saved.getStatus(),
						"received_at", saved.getReceivedAt()));
	}
}
