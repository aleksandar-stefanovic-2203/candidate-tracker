package com.manageitout.candidate_tracker.features.employee.changePassword;

import com.manageitout.candidate_tracker.features.employee.changePassword.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/employees")
@Tag(name = "Employees")
public interface ChangePasswordApi {

	@PutMapping(path = "/me/password", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Change the current employee's password")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Password changed"),
		@ApiResponse(responseCode = "400", description = "Invalid request or current password"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive")
	})
	ResponseEntity<Void> changePassword(
		@RequestBody PasswordChangeRequest request,
		HttpServletRequest httpRequest
	);
	
}
