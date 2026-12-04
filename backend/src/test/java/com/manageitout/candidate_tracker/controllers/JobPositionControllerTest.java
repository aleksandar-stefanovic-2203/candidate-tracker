package com.manageitout.candidate_tracker.controllers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.manageitout.candidate_tracker.controllers.job.JobPositionController;
import com.manageitout.candidate_tracker.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.models.Employee;
import com.manageitout.candidate_tracker.models.JobPosition;
import com.manageitout.candidate_tracker.security.SessionVerification;

class JobPositionControllerTest {

	private JobPositionRepository jobPositionRepository;
	private EmployeeRepository employeeRepository;
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		jobPositionRepository = mock(JobPositionRepository.class);
		employeeRepository = mock(EmployeeRepository.class);
		mockMvc = MockMvcBuilders
				.standaloneSetup(new JobPositionController(
						jobPositionRepository,
						new SessionVerification(employeeRepository)))
				.build();
	}

	@Test
	void getPositionsWithoutActiveFilterReturnsAllPositions() throws Exception {
		JobPosition position = position(1, true);
		when(jobPositionRepository.findAll()).thenReturn(List.of(position));

		mockMvc.perform(get("/api/positions"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].active").value(true));

		verify(jobPositionRepository).findAll();
		verifyNoMoreInteractions(jobPositionRepository);
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	void getPositionsWithActiveFilterReturnsMatchingPositions(boolean active) throws Exception {
		JobPosition position = position(2, active);
		when(jobPositionRepository.findByActive(active)).thenReturn(List.of(position));

		mockMvc.perform(get("/api/positions").param("active", Boolean.toString(active)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].active").value(active));

		verify(jobPositionRepository).findByActive(active);
		verifyNoMoreInteractions(jobPositionRepository);
	}

	@Test
	void updateActiveStatusChangesAndReturnsPosition() throws Exception {
		JobPosition position = position(3, true);
		when(employeeRepository.findById(12)).thenReturn(Optional.of(activeEmployee()));
		when(jobPositionRepository.findById(3)).thenReturn(Optional.of(position));
		when(jobPositionRepository.save(position)).thenReturn(position);

		mockMvc.perform(patch("/api/positions/3/active")
				.session(employeeSession())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"active\":false}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(3))
				.andExpect(jsonPath("$.active").value(false));

		verify(jobPositionRepository).findById(3);
		verify(jobPositionRepository).save(position);
		verifyNoMoreInteractions(jobPositionRepository);
	}

	@Test
	void updateActiveStatusRequiresEmployeeSession() throws Exception {
		mockMvc.perform(patch("/api/positions/3/active")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"active\":false}"))
				.andExpect(status().isUnauthorized());

		verifyNoMoreInteractions(jobPositionRepository, employeeRepository);
	}

	@Test
	void updateActiveStatusReturnsNotFoundForMissingPosition() throws Exception {
		when(employeeRepository.findById(12)).thenReturn(Optional.of(activeEmployee()));
		when(jobPositionRepository.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(patch("/api/positions/999/active")
				.session(employeeSession())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"active\":false}"))
				.andExpect(status().isNotFound());

		verify(jobPositionRepository).findById(999);
		verifyNoMoreInteractions(jobPositionRepository);
	}

	private JobPosition position(int id, boolean active) {
		JobPosition position = new JobPosition();
		position.setId(id);
		position.setTitle("Software Engineer");
		position.setActive(active);
		return position;
	}

	private Employee activeEmployee() {
		Employee employee = new Employee();
		employee.setId(12);
		employee.setActive(true);
		return employee;
	}

	private MockHttpSession employeeSession() {
		MockHttpSession session = new MockHttpSession();
		session.setAttribute(SessionVerification.EMPLOYEE_SESSION_KEY, 12);
		return session;
	}
}
