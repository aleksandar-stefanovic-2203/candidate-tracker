package com.manageitout.candidate_tracker.features.employee.getCurrent;

import com.manageitout.candidate_tracker.features.employee.getCurrent.contracts.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/employees")
@Tag(name = "Employees")
public interface GetCurrentEmployeeApi {

	@GetMapping("/me")
	@Operation(summary = "Get the authenticated employee")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Authenticated employee returned"),
		@ApiResponse(responseCode = "401", description = "Employee session is missing, expired, or inactive")
	})
	ResponseEntity<EmployeeProfile> currentEmployee(
		HttpServletRequest request
	);

}
