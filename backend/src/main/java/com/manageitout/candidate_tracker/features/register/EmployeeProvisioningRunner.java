package com.manageitout.candidate_tracker.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.manageitout.candidate_tracker.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.models.Employee;

@Component
public class EmployeeProvisioningRunner implements ApplicationRunner {

	private final EmployeeRepository employeeRepository;
	private final PasswordEncoder passwordEncoder;
	private final String name;
	private final String email;
	private final String password;

	public EmployeeProvisioningRunner(
			EmployeeRepository employeeRepository,
			PasswordEncoder passwordEncoder,
			@Value("${employee.provision.name:}") String name,
			@Value("${employee.provision.email:}") String email,
			@Value("${employee.provision.password:}") String password) {
		this.employeeRepository = employeeRepository;
		this.passwordEncoder = passwordEncoder;
		this.name = name;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		boolean hasName = StringUtils.hasText(name);
		boolean hasEmail = StringUtils.hasText(email);
		boolean hasPassword = StringUtils.hasText(password);

		if (!hasName && !hasEmail && !hasPassword) {
			return;
		}
		if (!hasName || !hasEmail || !hasPassword) {
			throw new IllegalStateException(
					"Employee provisioning requires EMPLOYEE_PROVISION_NAME, "
							+ "EMPLOYEE_PROVISION_EMAIL, and EMPLOYEE_PROVISION_PASSWORD.");
		}
		if (name.strip().length() < 2 || name.strip().length() > 100) {
			throw new IllegalStateException("Provisioned employee name must contain 2-100 characters.");
		}
		if (password.length() < PasswordPolicy.MIN_LENGTH || password.length() > PasswordPolicy.MAX_LENGTH) {
			throw new IllegalStateException(
					"Provisioned employee password must contain "
							+ PasswordPolicy.MIN_LENGTH + "-" + PasswordPolicy.MAX_LENGTH + " characters.");
		}
		if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
			throw new IllegalStateException("Provisioned employee email is invalid.");
		}

		String normalizedEmail = email.strip().toLowerCase();
		if (employeeRepository.findFirstByEmailIgnoreCase(normalizedEmail).isPresent()) {
			return;
		}

		Employee employee = new Employee();
		employee.setName(name.strip());
		employee.setEmail(normalizedEmail);
		employee.setPasswordHash(passwordEncoder.encode(password));
		employee.setActive(true);
		employeeRepository.save(employee);
	}
}
