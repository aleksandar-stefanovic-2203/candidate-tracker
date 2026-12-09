package com.manageitout.candidate_tracker.features.application.submit;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.dao.CVRepository;
import com.manageitout.candidate_tracker.common.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.common.models.Application;
import com.manageitout.candidate_tracker.common.models.ApplicationStatus;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import com.manageitout.candidate_tracker.features.application.submit.contracts.*;

@Service
public class SubmitApplicationService {

		private final ApplicationRepository applications;
		private final JobPositionRepository positions;
		private final CVRepository cvs;

		public SubmitApplicationService(ApplicationRepository applications, JobPositionRepository positions, CVRepository cvs) {
			this.applications = applications;
			this.positions = positions;
			this.cvs = cvs;
		}
		
		Map<String, Object> submit(ApplicationSubmission submission) {
			JobPosition position = null;
			if (submission.jobPositionId() != null) {
				position = positions.findById(submission.jobPositionId())
						.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job position not found"));
				if (!position.isActive()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job position is inactive");
			}
			String stored = cvs.store(submission.cv());
			Application application = new Application();
			application.setName(submission.name());
			application.setEmail(submission.email());
			application.setPhoneNumber(submission.phone());
			application.setJobPosition(position);
			application.setRecommendation(submission.recommendation());
			application.setCvOriginalName(submission.originalFilename());
			application.setCvStoredName(stored);
			application.setCvSizeBytes(submission.cvSize());
			application.setMessage(submission.message());
			application.setConsentGivenAt(submission.consentGivenAt());
			application.setReceivedAt(OffsetDateTime.now(ZoneOffset.UTC));
			application.setStatus(ApplicationStatus.NEW);
			try {
				Application saved = applications.save(application);
				return Map.of("id", saved.getId(), "status", saved.getStatus(), "received_at", saved.getReceivedAt());
			} catch (RuntimeException ex) {
				try { cvs.delete(stored); } catch (IOException cleanup) { ex.addSuppressed(cleanup); }
				throw ex;
			}
		}
	
}
