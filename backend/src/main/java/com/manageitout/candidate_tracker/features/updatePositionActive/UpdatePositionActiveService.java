package com.manageitout.candidate_tracker.features.updatePositionActive;

import java.util.Optional;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import com.manageitout.candidate_tracker.features.updatePositionActive.contracts.*;

@Service
public class UpdatePositionActiveService {
		private final JobPositionRepository positions;
		public UpdatePositionActiveService(JobPositionRepository positions) { this.positions = positions; }
		Optional<JobPosition> update(int id, boolean active) {
			Optional<JobPosition> result = positions.findById(id);
			if (result.isEmpty()) return Optional.empty();
			JobPosition position = result.get();
			position.setActive(active);
			return Optional.of(positions.save(position));
		}
	
}
