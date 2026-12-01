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
import com.manageitout.candidate_tracker.models.Application;
import com.manageitout.candidate_tracker.models.ApplicationStatus;
import com.manageitout.candidate_tracker.verification.ApplicationVerification;
import com.manageitout.candidate_tracker.verification.ApplicationVerification.VerifiedApplication;
import com.manageitout.candidate_tracker.verification.ApplicationVerification.VerifiedCv;

@RestController
public class ApplicationController implements ApplicationControllerApi {

	private final ApplicationRepository applicationRepository;
	private final ApplicationVerification applicationVerification;
	private final CVRepository cvRepository;

	public ApplicationController(
			ApplicationRepository applicationRepository,
			ApplicationVerification applicationVerification,
			CVRepository cvRepository) {
		this.applicationRepository = applicationRepository;
		this.applicationVerification = applicationVerification;
		this.cvRepository = cvRepository;
	}

	@Override
	public List<Application> getApplications() {
		return applicationRepository.findAll();
	}

	@Override
	public ResponseEntity<Map<String, Object>> submitApplication(
			Map<String, Object> form,
			MultipartFile cv) {
		VerifiedApplication verifiedApplication = applicationVerification.verifyApplication(form);
		Application existing = applicationRepository
				.findFirstByEmailIgnoreCase(verifiedApplication.email())
				.orElse(null);
		String previousCvStoredName = existing == null ? null : existing.getCvStoredName();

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
			saved = applicationRepository.saveOrUpdateByEmail(application);
		} catch (RuntimeException exception) {
			try {
				cvRepository.delete(storedFilename);
			} catch (IOException cleanupException) {
				exception.addSuppressed(cleanupException);
			}
			throw exception;
		}

		if (previousCvStoredName != null) {
			cvRepository.deleteReplaced(previousCvStoredName);
		}
		HttpStatus responseStatus = existing == null ? HttpStatus.CREATED : HttpStatus.OK;
		return ResponseEntity.status(responseStatus)
				.body(Map.of(
						"id", saved.getId(),
						"status", saved.getStatus(),
						"received_at", saved.getReceivedAt()));
	}
}
