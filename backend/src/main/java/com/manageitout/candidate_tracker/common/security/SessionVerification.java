package com.manageitout.candidate_tracker.common.security;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.manageitout.candidate_tracker.common.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.common.models.Employee;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Component
public class SessionVerification {

	public static final String EMPLOYEE_SESSION_KEY = "employeeId";

	private final EmployeeRepository employeeRepository;

	public SessionVerification(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	public Optional<Employee> verifyEmployeeSession(HttpServletRequest httpRequest) {
		HttpSession session = httpRequest.getSession(false);
		if (session == null) {
			return Optional.empty();
		}

		Object employeeId = session.getAttribute(EMPLOYEE_SESSION_KEY);
		if (!(employeeId instanceof Integer id)) {
			return Optional.empty();
		}

		return employeeRepository.findById(id)
				.filter(employee -> employee != null && employee.isActive());
	}
}
