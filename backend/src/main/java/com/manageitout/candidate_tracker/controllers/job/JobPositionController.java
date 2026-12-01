package com.manageitout.candidate_tracker.controllers.job;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.models.JobPosition;

@RestController
public class JobPositionController implements JobPositionControllerApi {

	private final JobPositionRepository jobPositionRepository;

	public JobPositionController(JobPositionRepository jobPositionRepository) {
		this.jobPositionRepository = jobPositionRepository;
	}

	@Override
	public List<JobPosition> getPositions(Boolean active) {
		return active == null
				? jobPositionRepository.findAll()
				: jobPositionRepository.findByActive(active);
	}
}
