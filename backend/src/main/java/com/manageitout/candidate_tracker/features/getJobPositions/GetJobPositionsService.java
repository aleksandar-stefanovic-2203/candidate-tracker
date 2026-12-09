package com.manageitout.candidate_tracker.features.getJobPositions;

import java.util.List;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.common.models.JobPosition;

@Service
public class GetJobPositionsService {

	private final JobPositionRepository positions;

	public GetJobPositionsService(JobPositionRepository positions) {
		this.positions = positions;
	}
	
	List<JobPosition> getPositions(Boolean active) {
		return active == null ? positions.findAll() : positions.findByActive(active);
	}
	
}
