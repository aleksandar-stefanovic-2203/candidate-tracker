package com.manageitout.candidate_tracker.features.submitApplication;

import com.manageitout.candidate_tracker.features.submitApplication.contracts.*;

import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RequestMapping("/api/applications")
@Tag(name = "Applications")
public interface SubmitApplicationApi {
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "Submit an application")
	ResponseEntity<Map<String, Object>> submitApplication(@RequestPart("application") Map<String, Object> form,
			@RequestPart("cv") MultipartFile cv);
}
