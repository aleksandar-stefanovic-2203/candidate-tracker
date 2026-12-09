package com.manageitout.candidate_tracker.features.addPosition;

import java.util.Optional;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import com.manageitout.candidate_tracker.features.addPosition.contracts.*;

@Service
public class AddPositionService {
		private final JobPositionRepository positions;
		public AddPositionService(JobPositionRepository positions) { this.positions = positions; }
		Optional<JobPosition> add(String title) {
			if (positions.existsByTitleIgnoreCase(title)) return Optional.empty();
			JobPosition position = new JobPosition();
			position.setTitle(title);
			position.setActive(true);
			return Optional.of(positions.save(position));
		}
	
}
