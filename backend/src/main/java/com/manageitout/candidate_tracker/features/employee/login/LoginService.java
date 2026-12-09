package com.manageitout.candidate_tracker.features.employee.login;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.features.employee.login.contracts.*;

@Service
public class LoginService {

		private final EmployeeRepository employees;
		private final PasswordEncoder encoder;
		private final String dummyHash;

		public LoginService(EmployeeRepository employees, PasswordEncoder encoder) {
			this.employees = employees;
			this.encoder = encoder;
			this.dummyHash = encoder.encode(UUID.randomUUID().toString());
		}

		Optional<Employee> login(LoginRequest request) {
			Employee employee = employees.findFirstByEmailIgnoreCase(request.email()).orElse(null);
			boolean matches = encoder.matches(request.password(), employee == null ? dummyHash : employee.getPasswordHash());
			OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
			
			// TODO: extract to sub-service
			if (employee == null) return Optional.empty();
			if (employee.getLockedUntil() != null && employee.getLockedUntil().isAfter(now)) return Optional.empty();
			if (employee.getLockedUntil() != null) {
				employee.setLockedUntil(null);
				employee.setFailedLoginAttempts(0);
				employees.save(employee);
			}
			if (!matches || !employee.isActive()) {
				if (employee.isActive()) {
					int attempts = employee.getFailedLoginAttempts() + 1;
					employee.setFailedLoginAttempts(attempts);
					if (attempts >= 5) {
						employee.setLockedUntil(now.plusMinutes(15));
						employee.setFailedLoginAttempts(0);
					}
					employees.save(employee);
				}
				return Optional.empty();
			}
			if (employee.getFailedLoginAttempts() != 0 || employee.getLockedUntil() != null) {
				employee.setFailedLoginAttempts(0);
				employee.setLockedUntil(null);
				employees.save(employee);
			}
			// -----------------------------

			return Optional.of(employee);
		}
	
}
