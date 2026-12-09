package com.manageitout.candidate_tracker.features.application.getStatusLogs;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.dao.ApplicationStatusLogRepository;
import com.manageitout.candidate_tracker.features.application.getStatusLogs.contracts.*;

@Service
public class GetStatusLogsService {

	private final ApplicationRepository applications;
	private final ApplicationStatusLogRepository logs;
	
	public GetStatusLogsService(ApplicationRepository applications, ApplicationStatusLogRepository logs) {
		this.applications = applications;
		this.logs = logs;
	}

	Optional<List<StatusLogResponse>> get(int applicationId) {
		if (applications.findById(applicationId).isEmpty()) return Optional.empty();
		
		return Optional.of(logs.findByApplicationId(applicationId).stream().map(StatusLogResponse::from).toList());
	}
	
}
