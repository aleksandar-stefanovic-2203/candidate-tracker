package com.manageitout.candidate_tracker.controllers.job;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.models.JobPosition;
import com.manageitout.candidate_tracker.security.SessionVerification;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class JobPositionController implements JobPositionControllerApi {

	private final JobPositionRepository jobPositionRepository;
	private final SessionVerification sessionVerification;

	public JobPositionController(
			JobPositionRepository jobPositionRepository,
			SessionVerification sessionVerification) {
		this.jobPositionRepository = jobPositionRepository;
		this.sessionVerification = sessionVerification;
	}

	@Override
	public List<JobPosition> getPositions(Boolean active) {
		return active == null
				? jobPositionRepository.findAll()
				: jobPositionRepository.findByActive(active);
	}

	@Override
	public ResponseEntity<JobPosition> createPosition(
			JobPositionRequest request,
			HttpServletRequest httpRequest) {
		var employee = sessionVerification.verifyEmployeeSession(httpRequest);
		if (employee.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		String title = request.title().trim();
		if (jobPositionRepository.existsByTitleIgnoreCase(title)) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}

		JobPosition position = new JobPosition();
		position.setTitle(title);
		position.setActive(true);
		return ResponseEntity.status(HttpStatus.CREATED).body(jobPositionRepository.save(position));
	}

	@Override
	public ResponseEntity<JobPosition> updateActiveStatus(
			int id,
			JobPositionActiveStatusRequest request,
			HttpServletRequest httpRequest) {
		var employee = sessionVerification.verifyEmployeeSession(httpRequest);
		if (employee.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		Optional<JobPosition> position = jobPositionRepository.findById(id);
		if (position.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		JobPosition updatedPosition = position.get();
		updatedPosition.setActive(request.active());
		return ResponseEntity.ok(jobPositionRepository.save(updatedPosition));
	}

	@Override
	public ResponseEntity<JobPosition> renamePosition(
			int id,
			JobPositionRequest request,
			HttpServletRequest httpRequest) {
		var employee = sessionVerification.verifyEmployeeSession(httpRequest);
		if (employee.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		Optional<JobPosition> position = jobPositionRepository.findById(id);
		if (position.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		String title = request.title().trim();
		if (jobPositionRepository.existsByTitleIgnoreCaseAndIdNot(title, id)) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}

		JobPosition updatedPosition = position.get();
		updatedPosition.setTitle(title);
		return ResponseEntity.ok(jobPositionRepository.save(updatedPosition));
	}
}
