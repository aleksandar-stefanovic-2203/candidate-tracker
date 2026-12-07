package com.manageitout.candidate_tracker.controllers.employee;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
			@ApiResponse(responseCode = "401", description = "Invalid credentials or login temporarily blocked")
	})
	ResponseEntity<EmployeeLoginResponse> login(
			@Valid @RequestBody EmployeeLoginRequest request,
			HttpServletRequest httpRequest);

	@GetMapping("/me")
	@Operation(summary = "Get the authenticated employee")
	ResponseEntity<EmployeeLoginResponse> currentEmployee(HttpServletRequest httpRequest);

	@PostMapping("/logout")
	@Operation(summary = "Log out the current employee")
	ResponseEntity<Void> logout(HttpServletRequest httpRequest);

	@PutMapping(path = "/me/password", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Change the current employee's password")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Password changed"),
			@ApiResponse(responseCode = "400", description = "Current password is incorrect or new password is invalid"),
			@ApiResponse(responseCode = "401", description = "Employee session is missing or expired")
	})
	ResponseEntity<Void> changePassword(
			@Valid @RequestBody EmployeePasswordChangeRequest request,
			HttpServletRequest httpRequest);
}
