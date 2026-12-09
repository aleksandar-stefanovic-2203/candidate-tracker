package com.manageitout.candidate_tracker.features.getJobPositions;


import java.util.List;

import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.JobPosition;


@RestController
public class GetJobPositionsController implements GetJobPositionsApi {

	private final GetJobPositionsValidator validator;
	private final GetJobPositionsService service;

	public GetJobPositionsController(GetJobPositionsValidator validator, GetJobPositionsService service) {
		this.validator = validator;
		this.service = service;
	}
	
	@Override
	public List<JobPosition> getPositions(Boolean active) {
		Boolean filter = validator.validate(active);
		return service.getPositions(filter);
	}

}
