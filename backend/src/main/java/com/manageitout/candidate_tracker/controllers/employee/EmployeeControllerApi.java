package com.manageitout.candidate_tracker.controllers.employee;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/employees")
@Tag(name = "Employees", description = "Employee authentication endpoints")
public interface EmployeeControllerApi {

	@PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Log in an employee", description = "Authenticates an active employee by email and password.")
	@ApiResponses({
			@ApiResponse(
					responseCode = "200",
					description = "Employee authenticated",
					content = @Content(schema = @Schema(implementation = EmployeeLoginResponse.class))),
			@ApiResponse(responseCode = "400", description = "Login request is invalid"),
			@ApiResponse(responseCode = "401", description = "Email or password is invalid")
	})
	ResponseEntity<EmployeeLoginResponse> login(@Valid @RequestBody EmployeeLoginRequest request);
}
