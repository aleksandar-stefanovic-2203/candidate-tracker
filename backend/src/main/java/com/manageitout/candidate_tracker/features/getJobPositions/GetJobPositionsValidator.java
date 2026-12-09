package com.manageitout.candidate_tracker.features.getJobPositions;

import org.springframework.stereotype.Component;

@Component
public class GetJobPositionsValidator {

	public GetJobPositionsValidator() {}
	
	Boolean validate(Boolean active) { return active; }
	
}
