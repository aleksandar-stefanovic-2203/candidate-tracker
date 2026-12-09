package com.manageitout.candidate_tracker.features.employee.login;

import com.manageitout.candidate_tracker.features.employee.login.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/employees")
@Tag(name = "Employees")
public interface LoginApi {

	@PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Log in an employee")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Login successful; employee session created"),
		@ApiResponse(responseCode = "400", description = "Invalid login request"),
		@ApiResponse(responseCode = "401", description = "Invalid credentials or inactive account")
	})
	ResponseEntity<EmployeeProfile> login(
		@RequestBody LoginRequest request,
		HttpServletRequest httpRequest
	);

}
