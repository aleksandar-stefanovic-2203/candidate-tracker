package com.manageitout.candidate_tracker.features.employee.logout;

import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Component
public class LogoutValidator {

	public LogoutValidator() {}
	
	HttpSession currentSession(HttpServletRequest request) { return request.getSession(false); }

}
