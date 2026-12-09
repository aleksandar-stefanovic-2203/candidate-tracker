package com.manageitout.candidate_tracker.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.json.JsonMapper;

import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.dao.CVRepository;
import com.manageitout.candidate_tracker.common.dao.EmployeeRepository;
import com.manageitout.candidate_tracker.common.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.common.models.Application;
import com.manageitout.candidate_tracker.common.models.ApplicationStatus;
import com.manageitout.candidate_tracker.common.models.Employee;
import com.manageitout.candidate_tracker.common.models.JobPosition;
import com.manageitout.candidate_tracker.common.security.SessionVerification;
import com.manageitout.candidate_tracker.features.application.getAll.GetApplicationsController;
import com.manageitout.candidate_tracker.features.application.getAll.GetApplicationsValidator;
import com.manageitout.candidate_tracker.features.application.getAll.GetApplicationsService;
import com.manageitout.candidate_tracker.features.application.get.GetApplicationController;
import com.manageitout.candidate_tracker.features.application.get.GetApplicationValidator;
import com.manageitout.candidate_tracker.features.application.get.GetApplicationService;
import com.manageitout.candidate_tracker.features.application.getCv.GetApplicationCvController;
import com.manageitout.candidate_tracker.features.application.getCv.GetApplicationCvValidator;
import com.manageitout.candidate_tracker.features.application.getCv.GetApplicationCvService;
import com.manageitout.candidate_tracker.features.application.submit.SubmitApplicationController;
import com.manageitout.candidate_tracker.features.application.submit.SubmitApplicationValidator;
import com.manageitout.candidate_tracker.features.application.submit.SubmitApplicationService;

class ApplicationControllerTest {

	private static final byte[] PDF_CONTENT = "%PDF-1.7\n".getBytes(StandardCharsets.US_ASCII);
	private static final String EMAIL = "alex@example.com";
	private static final String CONSENT_TIME = "2026-03-14T10:15:30Z";

	private ApplicationRepository applicationRepository;
	private EmployeeRepository employeeRepository;
	private JobPositionRepository jobPositionRepository;
	private MockMvc mockMvc;
	private final List<String> uploadedCvNames = new CopyOnWriteArrayList<>();
	private final List<Application> savedApplications = new CopyOnWriteArrayList<>();
	private final AtomicInteger nextApplicationId = new AtomicInteger(100);

	@BeforeEach
	void setUp() {
		applicationRepository = mock(ApplicationRepository.class);
		employeeRepository = mock(EmployeeRepository.class);
		jobPositionRepository = mock(JobPositionRepository.class);
		savedApplications.clear();
		uploadedCvNames.clear();
		nextApplicationId.set(100);
		doAnswer(invocation -> {
			Application application = invocation.getArgument(0);
			if (application.getId() == null) {
				application.setId(nextApplicationId.incrementAndGet());
			}
			uploadedCvNames.add(application.getCvStoredName());
			savedApplications.add(application);
			return application;
		}).when(applicationRepository).save(any(Application.class));

		mockMvc = MockMvcBuilders
				.standaloneSetup(
						new GetApplicationsController(
								new GetApplicationsValidator(new SessionVerification(employeeRepository)),
								new GetApplicationsService(applicationRepository)),
						new GetApplicationController(
								new GetApplicationValidator(new SessionVerification(employeeRepository)),
								new GetApplicationService(applicationRepository)),
						new GetApplicationCvController(
								new GetApplicationCvValidator(new SessionVerification(employeeRepository)),
								new GetApplicationCvService(applicationRepository, new CVRepository())),
						new SubmitApplicationController(
								new SubmitApplicationValidator(),
								new SubmitApplicationService(
										applicationRepository, jobPositionRepository, new CVRepository())))
				.build();
	}

	@AfterEach
	void removeUploadedTestFiles() throws IOException {
		Path uploadDirectory = Path.of("uploads").toAbsolutePath().normalize();
		for (String filename : uploadedCvNames) {
			Files.deleteIfExists(uploadDirectory.resolve(filename));
		}
	}

	@Test
	void getApplicationsReturnsAllApplications() throws Exception {
		Application application = new Application();
		application.setId(7);
		application.setName("Alex Candidate");
		application.setEmail(EMAIL);
		application.setPhoneNumber("+381601234567");
		application.setJobPosition(position(2, true));
		application.setRecommendation("LinkedIn");
		application.setMessage("Interested in the role");
		application.setReceivedAt(java.time.OffsetDateTime.parse("2026-03-14T10:15:30Z"));
		application.setStatus(ApplicationStatus.NEW);
		when(applicationRepository.findAll()).thenReturn(List.of(application));
		when(employeeRepository.findById(12)).thenReturn(Optional.of(activeEmployee()));
		MockHttpSession session = employeeSession();

		mockMvc.perform(get("/api/applications").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(7))
				.andExpect(jsonPath("$[0].name").value("Alex Candidate"))
				.andExpect(jsonPath("$[0].email").value(EMAIL))
				.andExpect(jsonPath("$[0].phoneNumber").value("+381601234567"))
				.andExpect(jsonPath("$[0].jobPosition.title").value("Software Engineer"))
				.andExpect(jsonPath("$[0].recommendation").value("LinkedIn"))
				.andExpect(jsonPath("$[0].message").value("Interested in the role"))
				.andExpect(jsonPath("$[0].receivedAt").value("2026-03-14T10:15:30Z"))
				.andExpect(jsonPath("$[0].status").value(ApplicationStatus.NEW.name()));

		verify(applicationRepository).findAll();
		verifyNoInteractions(jobPositionRepository);
	}

	@Test
	void getApplicationsRejectsRequestsWithoutEmployeeSession() throws Exception {
		mockMvc.perform(get("/api/applications"))
				.andExpect(status().isUnauthorized());

		verifyNoInteractions(applicationRepository);
		verifyNoInteractions(employeeRepository);
	}

	@Test
	void getApplicationsRejectsInactiveEmployees() throws Exception {
		Employee employee = activeEmployee();
		employee.setActive(false);
		when(employeeRepository.findById(12)).thenReturn(Optional.of(employee));

		mockMvc.perform(get("/api/applications").session(employeeSession()))
				.andExpect(status().isUnauthorized());

		verifyNoInteractions(applicationRepository);
	}

	@Test
	void getApplicationByIdReturnsApplication() throws Exception {
		Application application = new Application();
		application.setId(7);
		application.setName("Alex Candidate");
		application.setEmail(EMAIL);
		application.setPhoneNumber("+381601234567");
		application.setJobPosition(position(2, true));
		application.setRecommendation("LinkedIn");
		application.setReceivedAt(java.time.OffsetDateTime.parse("2026-03-14T10:15:30Z"));
		application.setStatus(ApplicationStatus.NEW);
		when(applicationRepository.findById(7)).thenReturn(Optional.of(application));
		when(employeeRepository.findById(12)).thenReturn(Optional.of(activeEmployee()));

		mockMvc.perform(get("/api/applications/7").session(employeeSession()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(7))
				.andExpect(jsonPath("$.name").value("Alex Candidate"))
				.andExpect(jsonPath("$.email").value(EMAIL))
				.andExpect(jsonPath("$.jobPosition.title").value("Software Engineer"));

		verify(applicationRepository).findById(7);
	}

	@Test
	void getApplicationByIdReturnsNotFoundWhenApplicationDoesNotExist() throws Exception {
		when(employeeRepository.findById(12)).thenReturn(Optional.of(activeEmployee()));
		when(applicationRepository.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/applications/999").session(employeeSession()))
				.andExpect(status().isNotFound());

		verify(applicationRepository).findById(999);
	}

	@Test
	void getApplicationByIdRejectsRequestsWithoutEmployeeSession() throws Exception {
		mockMvc.perform(get("/api/applications/7"))
				.andExpect(status().isUnauthorized());

		verifyNoInteractions(applicationRepository);
		verifyNoInteractions(employeeRepository);
	}

	@Test
	void getApplicationCvReturnsInlinePdfAndSupportsDownload() throws Exception {
		CVRepository files = new CVRepository();
		String storedFilename = files.store(PDF_CONTENT);
		uploadedCvNames.add(storedFilename);
		Application application = new Application();
		application.setId(7);
		application.setCvOriginalName("resume.pdf");
		application.setCvStoredName(storedFilename);
		when(applicationRepository.findById(7)).thenReturn(Optional.of(application));
		when(employeeRepository.findById(12)).thenReturn(Optional.of(activeEmployee()));
		MockHttpSession session = employeeSession();

		mockMvc.perform(get("/api/applications/7/cv").session(session))
				.andExpect(status().isOk())
				.andExpect(result -> {
					assertThat(result.getResponse().getContentType()).isEqualTo(MediaType.APPLICATION_PDF_VALUE);
					assertThat(result.getResponse().getContentAsByteArray()).containsExactly(PDF_CONTENT);
					assertThat(result.getResponse().getHeader("Content-Disposition")).contains("inline");
				});
		mockMvc.perform(get("/api/applications/7/cv")
				.param("download", "true")
				.session(session))
				.andExpect(status().isOk())
				.andExpect(result -> assertThat(result.getResponse().getHeader("Content-Disposition"))
						.contains("attachment"));

		verify(applicationRepository, times(2)).findById(7);
	}

	@Test
	void getApplicationCvRejectsRequestsWithoutEmployeeSession() throws Exception {
		mockMvc.perform(get("/api/applications/7/cv"))
				.andExpect(status().isUnauthorized());

		verifyNoInteractions(applicationRepository);
		verifyNoInteractions(employeeRepository);
	}

	@Test
	void getApplicationCvReturnsNotFoundWhenApplicationIsMissing() throws Exception {
		when(employeeRepository.findById(12)).thenReturn(Optional.of(activeEmployee()));
		when(applicationRepository.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/applications/999/cv").session(employeeSession()))
				.andExpect(status().isNotFound());

		verify(applicationRepository).findById(999);
	}

	@Test
	void submitApplicationCreatesFirstApplication() throws Exception {
		submit(validApplication(), pdfFile())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(101))
				.andExpect(jsonPath("$.status").value(ApplicationStatus.NEW.name()));

		verify(applicationRepository).save(any(Application.class));
	}

	@Test
	void submitApplicationWithInvalidFieldReturnsBadRequest() throws Exception {
		Map<String, Object> form = validApplication();
		form.put("email", "not-an-email");

		submit(form, pdfFile()).andExpect(status().isBadRequest());

		verifyNoInteractions(applicationRepository);
		verifyNoInteractions(jobPositionRepository);
	}

	@Test
	void submitApplicationForMissingPositionReturnsNotFound() throws Exception {
		Map<String, Object> form = validApplication();
		form.put("job_position_id", 999);
		when(jobPositionRepository.findById(999)).thenReturn(Optional.empty());

		submit(form, pdfFile())
				.andExpect(status().isNotFound())
				.andExpect(result -> assertThat(result.getResolvedException())
						.isInstanceOfSatisfying(
								ResponseStatusException.class,
								exception -> assertThat(exception.getReason()).isEqualTo("Job position not found")));

		verifyNoInteractions(applicationRepository);
	}

	@Test
	void submitApplicationForInactivePositionReturnsNotFound() throws Exception {
		Map<String, Object> form = validApplication();
		form.put("job_position_id", 2);
		when(jobPositionRepository.findById(2)).thenReturn(Optional.of(position(2, false)));

		submit(form, pdfFile())
				.andExpect(status().isNotFound())
				.andExpect(result -> assertThat(result.getResolvedException())
						.isInstanceOfSatisfying(
								ResponseStatusException.class,
								exception -> assertThat(exception.getReason()).isEqualTo("Job position is inactive")));

		verifyNoInteractions(applicationRepository);
	}

	@Test
	void submitApplicationWithOversizedCvReturnsContentTooLarge() throws Exception {
		byte[] oversizedPdf = new byte[5 * 1024 * 1024 + 1];
		System.arraycopy(PDF_CONTENT, 0, oversizedPdf, 0, PDF_CONTENT.length);
		MockMultipartFile cv = new MockMultipartFile(
				"cv",
				"resume.pdf",
				MediaType.APPLICATION_PDF_VALUE,
				oversizedPdf);

		submit(validApplication(), cv).andExpect(status().isContentTooLarge());
	}

	@Test
	void submitApplicationWithNonPdfCvReturnsUnsupportedMediaType() throws Exception {
		MockMultipartFile cv = new MockMultipartFile(
				"cv",
				"resume.txt",
				MediaType.TEXT_PLAIN_VALUE,
				"not a PDF".getBytes(StandardCharsets.UTF_8));

		submit(validApplication(), cv).andExpect(status().isUnsupportedMediaType());
	}

	@Test
	void submittingAgainWithSameEmailCreatesAnotherApplication() throws Exception {
		submit(validApplication(), pdfFile())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(101))
				.andExpect(jsonPath("$.status").value(ApplicationStatus.NEW.name()));

		Map<String, Object> secondForm = validApplication();
		secondForm.put("name", "Alex Candidate Again");
		submit(secondForm, pdfFile())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(102))
				.andExpect(jsonPath("$.status").value(ApplicationStatus.NEW.name()));

		assertThat(savedApplications).hasSize(2);
		assertThat(savedApplications.get(0)).isNotSameAs(savedApplications.get(1));
		assertThat(savedApplications.get(0).getEmail()).isEqualTo(EMAIL);
		assertThat(savedApplications.get(1).getEmail()).isEqualTo(EMAIL);
		assertThat(savedApplications.get(1).getName()).isEqualTo("Alex Candidate Again");
		verify(applicationRepository, times(2)).save(any(Application.class));
	}

	private ResultActions submit(Map<String, Object> form, MockMultipartFile cv) throws Exception {
		byte[] applicationJson = JsonMapper.builder().build().writeValueAsBytes(form);
		MockMultipartFile applicationPart = new MockMultipartFile(
				"application",
				"",
				MediaType.APPLICATION_JSON_VALUE,
				applicationJson);
		return mockMvc.perform(multipart("/api/applications")
				.file(applicationPart)
				.file(cv)
				.accept(MediaType.APPLICATION_JSON));
	}

	private Map<String, Object> validApplication() {
		return new HashMap<>(Map.of(
				"name", "Alex Candidate",
				"email", EMAIL,
				"phone_number", "+381601234567",
				"recommendation", "LinkedIn",
				"consent_given_at", CONSENT_TIME));
	}

	private MockMultipartFile pdfFile() {
		return new MockMultipartFile(
				"cv",
				"resume.pdf",
				MediaType.APPLICATION_PDF_VALUE,
				PDF_CONTENT);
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
		session.setAttribute("employeeId", 12);
		return session;
	}
}
