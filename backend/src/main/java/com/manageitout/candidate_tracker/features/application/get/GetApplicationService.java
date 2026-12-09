package com.manageitout.candidate_tracker.features.application.get;

import java.util.Optional;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.models.Application;

@Service
public class GetApplicationService {

	private final ApplicationRepository applications;

	public GetApplicationService(ApplicationRepository applications) {
		this.applications = applications;
	}
	
	Optional<Application> getApplication(int id) {
		return applications.findById(id);
	}
	
}
