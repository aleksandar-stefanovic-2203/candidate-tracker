package com.manageitout.candidate_tracker.features.employee.changePassword;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.features.employee.changePassword.contracts.*;

@Service
public class ChangePasswordService {

	private final EmployeeRepository employees;
	private final PasswordEncoder encoder;

	public ChangePasswordService(EmployeeRepository employees, PasswordEncoder encoder) {
		this.employees = employees;
		this.encoder = encoder;
	}
	
	boolean change(Employee employee, PasswordChangeRequest request) {
		if (!encoder.matches(request.currentPassword(), employee.getPasswordHash())) return false;
		
		employee.setPasswordHash(encoder.encode(request.newPassword()));
		employees.save(employee);
		
		return true;
	}
	
}
