package com.manageitout.candidate_tracker.features.application.get;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import com.manageitout.candidate_tracker.common.models.Application;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/applications")
@Tag(name = "Applications")
public interface GetApplicationApi {

	@GetMapping("/{id}")
	@Operation(summary = "Get an application")
	ResponseEntity<Application> getApplication(
		@PathVariable int id,
		HttpServletRequest request
	);

}
