package com.manageitout.candidate_tracker.controllers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.mock.web.MockHttpSession;

import com.manageitout.candidate_tracker.common.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import com.manageitout.candidate_tracker.features.employee.changePassword.ChangePasswordController;
import com.manageitout.candidate_tracker.features.employee.changePassword.ChangePasswordValidator;
import com.manageitout.candidate_tracker.features.employee.changePassword.ChangePasswordService;
import com.manageitout.candidate_tracker.features.employee.getCurrent.GetCurrentEmployeeController;
import com.manageitout.candidate_tracker.features.employee.getCurrent.GetCurrentEmployeeValidator;
import com.manageitout.candidate_tracker.features.employee.getCurrent.GetCurrentEmployeeService;
import com.manageitout.candidate_tracker.features.employee.login.LoginController;
import com.manageitout.candidate_tracker.features.employee.login.LoginValidator;
import com.manageitout.candidate_tracker.features.employee.login.LoginService;
import com.manageitout.candidate_tracker.features.employee.logout.LogoutController;
import com.manageitout.candidate_tracker.features.employee.logout.LogoutValidator;
import com.manageitout.candidate_tracker.features.employee.logout.LogoutService;

class EmployeeControllerTest {

	private static final String EMAIL = "employee@example.com";
	private static final String PASSWORD = "correct-password";

	private EmployeeRepository employeeRepository;
	private MockMvc mockMvc;
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void setUp() {
		employeeRepository = mock(EmployeeRepository.class);
		passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
		mockMvc = MockMvcBuilders
				.standaloneSetup(
						new LoginController(new LoginValidator(),
								new LoginService(employeeRepository, passwordEncoder)),
						new GetCurrentEmployeeController(
								new GetCurrentEmployeeValidator(new SessionVerification(employeeRepository)),
								new GetCurrentEmployeeService()),
						new LogoutController(new LogoutValidator(), new LogoutService()),
						new ChangePasswordController(
								new ChangePasswordValidator(new SessionVerification(employeeRepository)),
								new ChangePasswordService(employeeRepository, passwordEncoder)))
				.build();
	}

	@Test
	void loginReturnsEmployeeProfileWithoutPasswordHash() throws Exception {
		Employee employee = employee();
		when(employeeRepository.findFirstByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(employee));

		mockMvc.perform(post("/api/employees/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"employee@example.com","password":"correct-password"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(12))
				.andExpect(jsonPath("$.name").value("Alex Employee"))
				.andExpect(jsonPath("$.email").value(EMAIL))
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andExpect(jsonPath("$.password_hash").doesNotExist());

		verify(employeeRepository).findFirstByEmailIgnoreCase(EMAIL);
	}

	@Test
	void loginRejectsIncorrectPassword() throws Exception {
		when(employeeRepository.findFirstByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(employee()));

		mockMvc.perform(post("/api/employees/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"employee@example.com","password":"wrong-password"}
						"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void fifthIncorrectPasswordLocksEmployeeForFifteenMinutes() throws Exception {
		Employee employee = employee();
		employee.setFailedLoginAttempts(4);
		when(employeeRepository.findFirstByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(employee));

		mockMvc.perform(post("/api/employees/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"employee@example.com","password":"wrong-password"}
						"""))
				.andExpect(status().isUnauthorized());

		org.assertj.core.api.Assertions.assertThat(employee.getLockedUntil()).isNotNull();
		org.assertj.core.api.Assertions.assertThat(employee.getFailedLoginAttempts()).isZero();
		verify(employeeRepository).save(employee);
	}

	@Test
	void lockedEmployeeIsRejectedWithoutLeakingAccountStatus() throws Exception {
		Employee employee = employee();
		employee.setLockedUntil(java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC).plusMinutes(10));
		when(employeeRepository.findFirstByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(employee));

		mockMvc.perform(post("/api/employees/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"employee@example.com","password":"correct-password"}
						"""))
				.andExpect(status().isUnauthorized());

		org.assertj.core.api.Assertions.assertThat(employee.getLockedUntil()).isAfter(
				java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC));
	}

	@Test
	void loginRejectsInactiveEmployee() throws Exception {
		Employee employee = employee();
		employee.setActive(false);
		when(employeeRepository.findFirstByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(employee));

		mockMvc.perform(post("/api/employees/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"employee@example.com","password":"correct-password"}
						"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void loginRejectsUnknownEmail() throws Exception {
		when(employeeRepository.findFirstByEmailIgnoreCase(EMAIL)).thenReturn(Optional.empty());

		mockMvc.perform(post("/api/employees/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"employee@example.com","password":"correct-password"}
						"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void loginRejectsInvalidRequest() throws Exception {
		mockMvc.perform(post("/api/employees/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"not-an-email","password":""}
						"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void loginCreatesSessionAndLogoutInvalidatesIt() throws Exception {
		Employee employee = employee();
		when(employeeRepository.findFirstByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(employee));
		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));

		MvcResult loginResult = mockMvc.perform(post("/api/employees/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"employee@example.com","password":"correct-password"}
						"""))
				.andExpect(status().isOk())
				.andReturn();

		MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

		mockMvc.perform(get("/api/employees/me").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(12));

		mockMvc.perform(post("/api/employees/logout").session(session))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/employees/me").session(session))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void changePasswordUpdatesTheAuthenticatedEmployeesPassword() throws Exception {
		Employee employee = employee();
		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));
		MockHttpSession session = new MockHttpSession();
		session.setAttribute("employeeId", 12);

		mockMvc.perform(put("/api/employees/me/password")
				.session(session)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"currentPassword":"correct-password","newPassword":"new-password-123"}
						"""))
				.andExpect(status().isNoContent());

		verify(employeeRepository).save(employee);
		org.junit.jupiter.api.Assertions.assertTrue(
				passwordEncoder.matches("new-password-123", employee.getPasswordHash()));
	}

	@Test
	void changePasswordRejectsAnIncorrectCurrentPassword() throws Exception {
		Employee employee = employee();
		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));
		MockHttpSession session = new MockHttpSession();
		session.setAttribute("employeeId", 12);

		mockMvc.perform(put("/api/employees/me/password")
				.session(session)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"currentPassword":"wrong-password","newPassword":"new-password-123"}
						"""))
				.andExpect(status().isBadRequest());

		org.mockito.Mockito.verify(employeeRepository, org.mockito.Mockito.never()).save(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void changePasswordRequiresAnEmployeeSession() throws Exception {
		mockMvc.perform(put("/api/employees/me/password")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"currentPassword":"correct-password","newPassword":"new-password-123"}
						"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void changePasswordRejectsPasswordShorterThanTwelveCharacters() throws Exception {
		Employee employee = employee();
		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));
		MockHttpSession session = new MockHttpSession();
		session.setAttribute("employeeId", 12);

		mockMvc.perform(put("/api/employees/me/password")
				.session(session)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"currentPassword":"correct-password","newPassword":"short"}
						"""))
				.andExpect(status().isBadRequest());

		org.mockito.Mockito.verify(employeeRepository, org.mockito.Mockito.never()).save(org.mockito.ArgumentMatchers.any());
	}

	private Employee employee() {
		Employee employee = new Employee();
		employee.setId(12);
		employee.setName("Alex Employee");
		employee.setEmail(EMAIL);
		employee.setPasswordHash(passwordEncoder.encode(PASSWORD));
		employee.setActive(true);
		return employee;
	}
}
