package com.manageitout.candidate_tracker.features.employee.register;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.manageitout.candidate_tracker.common.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.features.employee.register.contracts.EmployeeProvisioningRequest;

@Service
public class EmployeeProvisioningService {

	private final EmployeeRepository employeeRepository;
	private final PasswordEncoder passwordEncoder;
	private final EmployeeProvisioningValidator validator;

	public EmployeeProvisioningService(
			EmployeeRepository employeeRepository,
			PasswordEncoder passwordEncoder,
			EmployeeProvisioningValidator validator) {
		this.employeeRepository = employeeRepository;
		this.passwordEncoder = passwordEncoder;
		this.validator = validator;
	}

	public void register(EmployeeProvisioningRequest request) {
		var validatedRequest = validator.validate(request);
		if (validatedRequest.isEmpty()) {
			return;
		}
		EmployeeProvisioningRequest validated = validatedRequest.get();
		if (employeeRepository.findFirstByEmailIgnoreCase(validated.email()).isPresent()) {
			return;
		}

		Employee employee = new Employee();
		employee.setName(validated.name());
		employee.setEmail(validated.email());
		employee.setPasswordHash(passwordEncoder.encode(validated.password()));
		employee.setActive(true);
		employeeRepository.save(employee);
	}
}
