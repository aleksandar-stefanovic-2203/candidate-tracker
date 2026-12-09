package com.manageitout.candidate_tracker.features.employee.register;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.manageitout.candidate_tracker.features.employee.register.contracts.EmployeeProvisioningRequest;

@Component
public class EmployeeProvisioningRunner implements ApplicationRunner {

	private final EmployeeProvisioningService employeeProvisioningService;
	private final String name;
	private final String email;
	private final String password;

	public EmployeeProvisioningRunner(
			EmployeeProvisioningService employeeProvisioningService,
			@Value("${employee.provision.name:}") String name,
			@Value("${employee.provision.email:}") String email,
			@Value("${employee.provision.password:}") String password) {
		this.employeeProvisioningService = employeeProvisioningService;
		this.name = name;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		employeeProvisioningService.register(new EmployeeProvisioningRequest(name, email, password));
	}
}
