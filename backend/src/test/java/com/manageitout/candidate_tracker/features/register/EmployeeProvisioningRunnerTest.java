package com.manageitout.candidate_tracker.security;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.manageitout.candidate_tracker.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.models.Employee;

class EmployeeProvisioningRunnerTest {

	@Test
	void createsEmployeeWithEncodedPasswordAtStartup() {
		EmployeeRepository repository = mock(EmployeeRepository.class);
		PasswordEncoder encoder = mock(PasswordEncoder.class);
		when(repository.findFirstByEmailIgnoreCase("zaposleni@firma.rs")).thenReturn(Optional.empty());
		when(encoder.encode("Probna-Lozinka-01")).thenReturn("{bcrypt}encoded");

		EmployeeProvisioningRunner runner = new EmployeeProvisioningRunner(
				repository,
				encoder,
				"Ime Prezime",
				"Zaposleni@Firma.rs",
				"Probna-Lozinka-01");
		runner.run(new DefaultApplicationArguments());

		verify(repository).findFirstByEmailIgnoreCase("zaposleni@firma.rs");
		verify(repository).save(org.mockito.ArgumentMatchers.argThat(employee ->
				employee.getName().equals("Ime Prezime")
						&& employee.getEmail().equals("zaposleni@firma.rs")
						&& employee.isActive()
						&& employee.getPasswordHash().equals("{bcrypt}encoded")));
	}

	@Test
	void skipsProvisioningWhenConfigurationIsEmpty() {
		EmployeeRepository repository = mock(EmployeeRepository.class);
		PasswordEncoder encoder = mock(PasswordEncoder.class);
		EmployeeProvisioningRunner runner = new EmployeeProvisioningRunner(
				repository, encoder, "", "", "");

		runner.run(new DefaultApplicationArguments());

		verifyNoInteractions(repository, encoder);
	}

	@Test
	void doesNotReplaceExistingEmployee() {
		EmployeeRepository repository = mock(EmployeeRepository.class);
		PasswordEncoder encoder = mock(PasswordEncoder.class);
		Employee existing = new Employee();
		existing.setEmail("zaposleni@firma.rs");
		when(repository.findFirstByEmailIgnoreCase("zaposleni@firma.rs")).thenReturn(Optional.of(existing));

		EmployeeProvisioningRunner runner = new EmployeeProvisioningRunner(
				repository,
				encoder,
				"Ime Prezime",
				"zaposleni@firma.rs",
				"Probna-Lozinka-01");
		runner.run(new DefaultApplicationArguments());

		verify(repository).findFirstByEmailIgnoreCase("zaposleni@firma.rs");
		verifyNoInteractions(encoder);
	}

	@Test
	void rejectsPartialProvisioningConfiguration() {
		EmployeeRepository repository = mock(EmployeeRepository.class);
		PasswordEncoder encoder = mock(PasswordEncoder.class);
		EmployeeProvisioningRunner runner = new EmployeeProvisioningRunner(
				repository,
				encoder,
				"Ime Prezime",
				"",
				"Probna-Lozinka-01");

		assertThatThrownBy(() -> runner.run(new DefaultApplicationArguments()))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("EMPLOYEE_PROVISION");
	}
}
