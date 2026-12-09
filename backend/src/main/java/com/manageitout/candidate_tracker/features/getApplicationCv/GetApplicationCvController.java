package com.manageitout.candidate_tracker.features.getApplicationCv;



import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;


import jakarta.servlet.http.HttpServletRequest;

@RestController
public class GetApplicationCvController implements GetApplicationCvApi {
	private final GetApplicationCvValidator validator;
	private final GetApplicationCvService service;
	public GetApplicationCvController(GetApplicationCvValidator validator, GetApplicationCvService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<byte[]> getApplicationCv(int id, boolean download, HttpServletRequest request) {
		if (validator.employee(request).isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		return service.getCv(id, download);
	}








}
