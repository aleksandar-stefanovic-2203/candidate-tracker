package com.manageitout.candidate_tracker.features.employee.logout;

import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpSession;

@Service
public class LogoutService {

	public LogoutService() {}
	
	void logout(HttpSession session) {
		if (session != null) session.invalidate();
	}

}
