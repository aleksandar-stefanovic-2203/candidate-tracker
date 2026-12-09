package com.manageitout.candidate_tracker.features.employee.changePassword;

import com.manageitout.candidate_tracker.features.employee.changePassword.contracts.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/employees")
@Tag(name = "Employees")
public interface ChangePasswordApi {

	@PutMapping(path = "/me/password", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Change the current employee's password")
	ResponseEntity<Void> changePassword(
		@RequestBody PasswordChangeRequest request,
		HttpServletRequest httpRequest
	);
	
}
