package com.manageitout.candidate_tracker.controllers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import com.manageitout.candidate_tracker.common.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.common.dao.NoteRepository;
import com.manageitout.candidate_tracker.common.models.Application;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.models.Note;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import com.manageitout.candidate_tracker.features.application.addNote.AddNoteController;
import com.manageitout.candidate_tracker.features.application.addNote.AddNoteValidator;
import com.manageitout.candidate_tracker.features.application.addNote.AddNoteService;
import com.manageitout.candidate_tracker.features.application.getNotes.GetNotesController;
import com.manageitout.candidate_tracker.features.application.getNotes.GetNotesValidator;
import com.manageitout.candidate_tracker.features.application.getNotes.GetNotesService;

class ApplicationNoteControllerTest {

	private ApplicationRepository applicationRepository;
	private EmployeeRepository employeeRepository;
	private NoteRepository noteRepository;
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		applicationRepository = mock(ApplicationRepository.class);
		employeeRepository = mock(EmployeeRepository.class);
		noteRepository = mock(NoteRepository.class);
		mockMvc = MockMvcBuilders
				.standaloneSetup(
						new AddNoteController(
								new AddNoteValidator(new SessionVerification(employeeRepository)),
								new AddNoteService(applicationRepository, noteRepository)),
						new GetNotesController(
								new GetNotesValidator(new SessionVerification(employeeRepository)),
								new GetNotesService(applicationRepository, noteRepository)))
				.build();
	}

	@Test
	void getNotesReturnsApplicationNotes() throws Exception {
		Application application = new Application();
		application.setId(42);
		Employee employee = activeEmployee();

		Note note = new Note();
		note.setId(5);
		note.setMessage("Zakazan razgovor.");
		note.setCreatedAt(OffsetDateTime.parse("2026-03-16T10:15:30Z"));
		note.setApplication(application);
		note.setEmployee(employee);

		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));
		when(applicationRepository.findById(42)).thenReturn(Optional.of(application));
		when(noteRepository.findByApplicationId(42)).thenReturn(List.of(note));

		mockMvc.perform(get("/api/applications/42/notes").session(employeeSession()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].message").value("Zakazan razgovor."))
				.andExpect(jsonPath("$[0].employeeName").value("Employee"));

		verify(applicationRepository).findById(42);
		verify(noteRepository).findByApplicationId(42);
		verifyNoMoreInteractions(applicationRepository, noteRepository);
	}

	@Test
	void createNoteAddsNoteToApplication() throws Exception {
		Application application = new Application();
		application.setId(42);
		Employee employee = activeEmployee();
		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));
		when(applicationRepository.findById(42)).thenReturn(Optional.of(application));
		when(noteRepository.save(org.mockito.ArgumentMatchers.any(Note.class))).thenAnswer(invocation -> {
			Note note = invocation.getArgument(0);
			note.setId(6);
			return note;
		});

		mockMvc.perform(post("/api/applications/42/notes")
				.session(employeeSession())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"message\":\"Pozvati kandidata sutra.\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(6))
				.andExpect(jsonPath("$.message").value("Pozvati kandidata sutra."));

		verify(applicationRepository).findById(42);
		verify(noteRepository).save(org.mockito.ArgumentMatchers.any(Note.class));
		verifyNoMoreInteractions(applicationRepository, noteRepository);
	}

	@Test
	void noteEndpointsRequireEmployeeSession() throws Exception {
		mockMvc.perform(get("/api/applications/42/notes"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/applications/42/notes")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"message\":\"Test\"}"))
				.andExpect(status().isUnauthorized());

		verifyNoMoreInteractions(applicationRepository, noteRepository, employeeRepository);
	}

	private Employee activeEmployee() {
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
