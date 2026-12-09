package com.manageitout.candidate_tracker.controllers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.dao.ApplicationStatusLogRepository;
import com.manageitout.candidate_tracker.common.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.common.models.Application;
import com.manageitout.candidate_tracker.common.models.ApplicationStatus;
import com.manageitout.candidate_tracker.common.models.ApplicationStatusLog;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import com.manageitout.candidate_tracker.features.application.getStatusLogs.GetStatusLogsController;
import com.manageitout.candidate_tracker.features.application.getStatusLogs.GetStatusLogsValidator;
import com.manageitout.candidate_tracker.features.application.getStatusLogs.GetStatusLogsService;
import com.manageitout.candidate_tracker.features.application.updateStatus.UpdateStatusController;
import com.manageitout.candidate_tracker.features.application.updateStatus.UpdateStatusValidator;
import com.manageitout.candidate_tracker.features.application.updateStatus.UpdateStatusService;

class ApplicationStatusControllerTest {

	private ApplicationRepository applicationRepository;
	private ApplicationStatusLogRepository statusLogRepository;
	private EmployeeRepository employeeRepository;
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		applicationRepository = mock(ApplicationRepository.class);
		statusLogRepository = mock(ApplicationStatusLogRepository.class);
		employeeRepository = mock(EmployeeRepository.class);
		mockMvc = MockMvcBuilders
				.standaloneSetup(
						new UpdateStatusController(
								new UpdateStatusValidator(new SessionVerification(employeeRepository)),
								new UpdateStatusService(applicationRepository, statusLogRepository)),
						new GetStatusLogsController(
								new GetStatusLogsValidator(new SessionVerification(employeeRepository)),
								new GetStatusLogsService(applicationRepository, statusLogRepository)))
				.build();
	}

	@Test
	void updatesStatusAndCreatesHistoryLog() throws Exception {
		Application application = application();
		Employee employee = employee();
		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));
		when(applicationRepository.findById(42)).thenReturn(Optional.of(application));
		when(applicationRepository.save(application)).thenReturn(application);
		when(statusLogRepository.save(org.mockito.ArgumentMatchers.any(ApplicationStatusLog.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		mockMvc.perform(patch("/api/applications/42/status")
				.session(employeeSession())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"status\":\"INVITED\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("INVITED"));

		verify(applicationRepository).findById(42);
		verify(applicationRepository).save(application);
		verify(statusLogRepository).save(org.mockito.ArgumentMatchers.any(ApplicationStatusLog.class));
		verifyNoMoreInteractions(applicationRepository, statusLogRepository);
	}

	@Test
	void returnsStatusHistory() throws Exception {
		Application application = application();
		Employee employee = employee();
		ApplicationStatusLog log = new ApplicationStatusLog();
		log.setId(8);
		log.setOldStatus(ApplicationStatus.NEW);
		log.setNewStatus(ApplicationStatus.ACCEPTED);
		log.setChangedAt(OffsetDateTime.parse("2026-03-16T11:15:30Z"));
		log.setApplication(application);
		log.setEmployee(employee);

		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));
		when(applicationRepository.findById(42)).thenReturn(Optional.of(application));
		when(statusLogRepository.findByApplicationId(42)).thenReturn(List.of(log));

		mockMvc.perform(get("/api/applications/42/status-history").session(employeeSession()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].oldStatus").value("NEW"))
				.andExpect(jsonPath("$[0].newStatus").value("ACCEPTED"))
				.andExpect(jsonPath("$[0].employeeName").value("Employee"));

		verify(applicationRepository).findById(42);
		verify(statusLogRepository).findByApplicationId(42);
		verifyNoMoreInteractions(applicationRepository, statusLogRepository);
	}

	private Application application() {
		Application application = new Application();
		application.setId(42);
		application.setStatus(ApplicationStatus.NEW);
		return application;
	}

	private Employee employee() {
		Employee employee = new Employee();
		employee.setId(12);
		employee.setName("Employee");
		employee.setEmail("employee@example.com");
		employee.setActive(true);
		return employee;
	}

	private MockHttpSession employeeSession() {
		MockHttpSession session = new MockHttpSession();
		session.setAttribute(SessionVerification.EMPLOYEE_SESSION_KEY, 12);
		return session;
	}
}
