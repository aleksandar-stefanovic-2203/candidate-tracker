package com.manageitout.candidate_tracker.features.application.getAll;

import java.util.List;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.models.Application;

@Service
public class GetApplicationsService {

		private final ApplicationRepository applications;

		public GetApplicationsService(ApplicationRepository applications) {
			this.applications = applications;
		}
		
		List<Application> getApplications() {
			return applications.findAll();
		}
	
}
