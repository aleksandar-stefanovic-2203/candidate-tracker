package com.manageitout.candidate_tracker.features.updateStatus;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.dao.ApplicationStatusLogRepository;
import com.manageitout.candidate_tracker.common.models.Application;
import com.manageitout.candidate_tracker.common.models.ApplicationStatus;
import com.manageitout.candidate_tracker.common.models.ApplicationStatusLog;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.features.updateStatus.contracts.*;

@Service
public class UpdateStatusService {
		private final ApplicationRepository applications;
		private final ApplicationStatusLogRepository logs;
		public UpdateStatusService(ApplicationRepository applications, ApplicationStatusLogRepository logs) {
			this.applications = applications;
			this.logs = logs;
		}
		@Transactional
		Optional<Application> update(int id, Employee employee, ApplicationStatus status) {
			Optional<Application> result = applications.findById(id);
			if (result.isEmpty()) return Optional.empty();
			Application application = result.get();
			if (application.getStatus() != status) {
				ApplicationStatusLog log = new ApplicationStatusLog();
				log.setOldStatus(application.getStatus());
				log.setNewStatus(status);
				log.setChangedAt(OffsetDateTime.now(ZoneOffset.UTC));
				log.setApplication(application);
				log.setEmployee(employee);
				application.setStatus(status);
				applications.save(application);
				logs.save(log);
			}
			return Optional.of(application);
		}
	
}
