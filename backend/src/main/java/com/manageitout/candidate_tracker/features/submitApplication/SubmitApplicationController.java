package com.manageitout.candidate_tracker.features.submitApplication;

import com.manageitout.candidate_tracker.features.submitApplication.contracts.*;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;



@RestController
public class SubmitApplicationController implements SubmitApplicationApi {
	private final SubmitApplicationValidator validator;
	private final SubmitApplicationService service;
	public SubmitApplicationController(SubmitApplicationValidator validator, SubmitApplicationService service) {
		this.validator = validator;
		this.service = service;
	}

	@Override
	public ResponseEntity<Map<String, Object>> submitApplication(Map<String, Object> form, MultipartFile cv) {
		ApplicationSubmission submission = validator.validate(form, cv);
		return ResponseEntity.status(HttpStatus.CREATED).body(service.submit(submission));
	}








}
