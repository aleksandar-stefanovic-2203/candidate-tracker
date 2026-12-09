package com.manageitout.candidate_tracker.features.getCurrentEmployee;

import com.manageitout.candidate_tracker.features.getCurrentEmployee.contracts.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/employees")
@Tag(name = "Employees")
public interface GetCurrentEmployeeApi {

	@GetMapping("/me")
	@Operation(summary = "Get the authenticated employee")
	ResponseEntity<EmployeeProfile> currentEmployee(
		HttpServletRequest request
	);

}
