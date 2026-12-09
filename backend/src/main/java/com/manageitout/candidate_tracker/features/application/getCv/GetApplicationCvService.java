package com.manageitout.candidate_tracker.features.application.getCv;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.manageitout.candidate_tracker.common.dao.ApplicationRepository;
import com.manageitout.candidate_tracker.common.dao.CVRepository;
import com.manageitout.candidate_tracker.common.models.Application;

@Service
public class GetApplicationCvService {

	private final ApplicationRepository applications;
	private final CVRepository cvs;

	public GetApplicationCvService(ApplicationRepository applications, CVRepository cvs) {
		this.applications = applications;
		this.cvs = cvs;
	}
	
	ResponseEntity<byte[]> getCv(int id, boolean download) {
		Optional<Application> application = applications.findById(id);
		if (application.isEmpty()) return ResponseEntity.notFound().build();
		// Refactor?
		Application record = application.get();
		Optional<byte[]> contents = cvs.findContents(record.getCvStoredName());
		if (contents.isEmpty()) return ResponseEntity.notFound().build();
		
		ContentDisposition disposition = ContentDisposition.builder(download ? "attachment" : "inline")
				.filename(record.getCvOriginalName(), StandardCharsets.UTF_8).build();
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PDF);
		headers.setContentDisposition(disposition);

		return ResponseEntity.ok().headers(headers).body(contents.get());
	}
	
}
