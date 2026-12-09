package com.manageitout.candidate_tracker.features.employee.logout;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/employees")
@Tag(name = "Employees")
public interface LogoutApi {

	@PostMapping("/logout")
	@Operation(summary = "Log out the current employee")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Session invalidated")
	})
	ResponseEntity<Void> logout(HttpServletRequest request);

}
