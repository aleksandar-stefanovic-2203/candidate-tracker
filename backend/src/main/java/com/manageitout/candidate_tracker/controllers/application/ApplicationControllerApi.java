package com.manageitout.candidate_tracker.controllers.application;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.manageitout.candidate_tracker.models.Application;
import com.manageitout.candidate_tracker.openapi.OpenApiSchemas;

@RequestMapping("/api/applications")
@Tag(name = "Applications", description = "Application submission and review endpoints")
public interface ApplicationControllerApi {

	@GetMapping
	@Operation(summary = "List applications", description = "Returns all submitted applications to an active employee.")
	@ApiResponses({
			@ApiResponse(
					responseCode = "200",
					description = "Applications returned",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = Application.class)))),
			@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive")
	})
	ResponseEntity<List<Application>> getApplications(HttpServletRequest httpRequest);

	@GetMapping("/{id}")
	@Operation(summary = "Get an application", description = "Returns one application to an active employee.")
	@ApiResponses({
			@ApiResponse(
					responseCode = "200",
					description = "Application returned",
					content = @Content(schema = @Schema(implementation = Application.class))),
			@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
			@ApiResponse(responseCode = "404", description = "Application was not found")
	})
	ResponseEntity<Application> getApplicationById(
			@PathVariable int id,
			HttpServletRequest httpRequest);

	@GetMapping("/{id}/cv")
	@Operation(
			summary = "Get an application CV",
			description = "Returns an application's CV inline, or as an attachment when download=true.")
	@ApiResponses({
			@ApiResponse(
					responseCode = "200",
					description = "CV returned",
					content = @Content(
							mediaType = MediaType.APPLICATION_PDF_VALUE,
							schema = @Schema(type = "string", format = "binary"))),
			@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive"),
			@ApiResponse(responseCode = "404", description = "Application or CV was not found")
	})
	ResponseEntity<byte[]> getApplicationCv(
			@PathVariable int id,
			@Parameter(description = "When true, returns the CV as a downloadable attachment.")
			@RequestParam(defaultValue = "false") boolean download,
			HttpServletRequest httpRequest);

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(
			summary = "Submit an application",
			description = """
					Submits a new candidate application. Multiple applications may use the same email address.
					The `application` part is JSON. Required fields are `name` (2-100 characters), `email` (valid
					address, up to 254 characters), `phone_number` (6-20 characters), `recommendation`
					(2-100 characters), and `consent_given_at` (ISO 8601 date-time). `job_position_id` and `message`
					are optional; the message may be up to 1000 characters. The required `cv` part must be a PDF no
					larger than 5 MB.
					""",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					required = true,
					content = @Content(
							mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
							schema = @Schema(implementation = OpenApiSchemas.ApplicationSubmissionForm.class),
							encoding = @Encoding(name = "application", contentType = MediaType.APPLICATION_JSON_VALUE))))
	@ApiResponses({
			@ApiResponse(
					responseCode = "201",
					description = "New application created",
					content = @Content(schema = @Schema(implementation = OpenApiSchemas.ApplicationSubmissionResponse.class))),
			@ApiResponse(responseCode = "400", description = "Application fields or uploaded file are invalid"),
			@ApiResponse(responseCode = "404", description = "The specified job position does not exist or is inactive"),
			@ApiResponse(responseCode = "413", description = "The CV exceeds the 5 MB limit"),
			@ApiResponse(responseCode = "415", description = "The CV is not a PDF")
	})
	ResponseEntity<Map<String, Object>> submitApplication(
			@RequestPart("application") Map<String, Object> form,
			@RequestPart("cv") MultipartFile cv);
}
