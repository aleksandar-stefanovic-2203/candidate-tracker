package com.manageitout.candidate_tracker.features.employee.register;

import java.util.regex.Pattern;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.manageitout.candidate_tracker.common.security.PasswordPolicy;
import com.manageitout.candidate_tracker.features.employee.register.contracts.EmployeeProvisioningRequest;

@Component
public class EmployeeProvisioningValidator {

	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

	public Optional<EmployeeProvisioningRequest> validate(EmployeeProvisioningRequest request) {
		boolean hasName = StringUtils.hasText(request.name());
		boolean hasEmail = StringUtils.hasText(request.email());
		boolean hasPassword = StringUtils.hasText(request.password());

		if (!hasName && !hasEmail && !hasPassword) {
			return Optional.empty();
		}
		if (!hasName || !hasEmail || !hasPassword) {
			throw new IllegalStateException(
					"Employee provisioning requires EMPLOYEE_PROVISION_NAME, "
							+ "EMPLOYEE_PROVISION_EMAIL, and EMPLOYEE_PROVISION_PASSWORD.");
		}

		String name = request.name().strip();
		String email = request.email().strip();
		if (name.length() < 2 || name.length() > 100) {
			throw new IllegalStateException("Provisioned employee name must contain 2-100 characters.");
		}
		if (request.password().length() < PasswordPolicy.MIN_LENGTH
				|| request.password().length() > PasswordPolicy.MAX_LENGTH) {
			throw new IllegalStateException(
					"Provisioned employee password must contain "
							+ PasswordPolicy.MIN_LENGTH + "-" + PasswordPolicy.MAX_LENGTH + " characters.");
		}
		if (!EMAIL_PATTERN.matcher(email).matches()) {
			throw new IllegalStateException("Provisioned employee email is invalid.");
		}

		return Optional.of(new EmployeeProvisioningRequest(
				name,
				email.toLowerCase(Locale.ROOT),
				request.password()
			)
		);
	}
}
