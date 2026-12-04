package com.manageitout.candidate_tracker.controllers.application;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.manageitout.candidate_tracker.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.dao.CVRepository;
import com.manageitout.candidate_tracker.models.Application;
import com.manageitout.candidate_tracker.models.ApplicationStatus;
import com.manageitout.candidate_tracker.security.SessionVerification;
import com.manageitout.candidate_tracker.verification.ApplicationVerification;
import com.manageitout.candidate_tracker.verification.ApplicationVerification.VerifiedApplication;
import com.manageitout.candidate_tracker.verification.ApplicationVerification.VerifiedCv;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class ApplicationController implements ApplicationControllerApi {

	private final ApplicationRepository applicationRepository;
	private final SessionVerification sessionVerification;
	private final ApplicationVerification applicationVerification;
	private final CVRepository cvRepository;

	public ApplicationController(
			ApplicationRepository applicationRepository,
			SessionVerification sessionVerification,
			ApplicationVerification applicationVerification,
			CVRepository cvRepository) {
		this.applicationRepository = applicationRepository;
		this.sessionVerification = sessionVerification;
		this.applicationVerification = applicationVerification;
		this.cvRepository = cvRepository;
	}

	@Override
	public ResponseEntity<List<Application>> getApplications(HttpServletRequest httpRequest) {
		return sessionVerification.verifyEmployeeSession(httpRequest)
				.map(employee -> ResponseEntity.ok(applicationRepository.findAll()))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@Override
	public ResponseEntity<Application> getApplicationById(int id, HttpServletRequest httpRequest) {
		return sessionVerification.verifyEmployeeSession(httpRequest)
				.map(employee -> applicationRepository.findById(id)
						.<ResponseEntity<Application>>map(ResponseEntity::ok)
						.orElseGet(() -> ResponseEntity.notFound().build()))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@Override
	public ResponseEntity<byte[]> getApplicationCv(int id, boolean download, HttpServletRequest httpRequest) {
		if (sessionVerification.verifyEmployeeSession(httpRequest).isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		Optional<Application> application = applicationRepository.findById(id);
		if (application.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Application applicationRecord = application.get();
		Optional<byte[]> contents = cvRepository.findContents(applicationRecord.getCvStoredName());
		if (contents.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		String dispositionType = download ? "attachment" : "inline";
		ContentDisposition contentDisposition = ContentDisposition.builder(dispositionType)
				.filename(applicationRecord.getCvOriginalName(), StandardCharsets.UTF_8)
				.build();
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PDF);
		headers.setContentDisposition(contentDisposition);
		return ResponseEntity.ok().headers(headers).body(contents.get());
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
