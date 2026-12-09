package com.manageitout.candidate_tracker.features.position.rename;

import java.util.Optional;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import com.manageitout.candidate_tracker.features.position.rename.contracts.*;

@Service
public class RenamePositionService {

		private final JobPositionRepository positions;

		public RenamePositionService(JobPositionRepository positions) {
			this.positions = positions;
		}

		UpdateResult rename(int id, String title) {
			Optional<JobPosition> current = positions.findById(id);
			if (current.isEmpty()) return UpdateResult.notFound();

			if (positions.existsByTitleIgnoreCaseAndIdNot(title, id)) return UpdateResult.conflict();
			
			JobPosition position = current.get();
			position.setTitle(title);
			return UpdateResult.updated(positions.save(position));
		}
	
}
