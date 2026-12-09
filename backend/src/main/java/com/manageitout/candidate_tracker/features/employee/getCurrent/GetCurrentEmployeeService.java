package com.manageitout.candidate_tracker.features.employee.getCurrent;

import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.features.employee.getCurrent.contracts.*;

@Service
public class GetCurrentEmployeeService {

	EmployeeProfile profile(Employee employee) {
		return new EmployeeProfile(
			employee.getId(),
			employee.getName(),
			employee.getEmail()
		);
	}
	
}
