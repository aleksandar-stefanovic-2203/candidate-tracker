package com.manageitout.candidate_tracker.features.application.submit;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.manageitout.candidate_tracker.features.application.submit.contracts.*;

@Component
public class SubmitApplicationValidator {
	
		private static final long MAX_SIZE = 5L * 1024 * 1024;
		private static final byte[] PDF_SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);
		private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

		public SubmitApplicationValidator() {}

		ApplicationSubmission validate(Map<String, Object> form, MultipartFile file) {
			String name = requiredText(form, "name", 2, 100);
			String email = requiredText(form, "email", 1, 254);
			if (!EMAIL.matcher(email).matches()) badRequest("Invalid email address");
			String phone = requiredText(form, "phone_number", 6, 20);
			String recommendation = requiredText(form, "recommendation", 2, 100);
			String message = optionalText(form, "message", 1000);
			
			OffsetDateTime consent;
			try {
				Object value = form.get("consent_given_at");
				if (!(value instanceof String)) badRequest("consent_given_at is required");
				consent = OffsetDateTime.parse((String) form.get("consent_given_at"));
			} catch (java.time.format.DateTimeParseException ex) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid consent_given_at", ex);
			}

			Integer positionId = parsePositionId(form.get("job_position_id"));

			if (file == null || file.isEmpty()) badRequest("CV file is required");
			if (file.getSize() > MAX_SIZE) throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "CV must not exceed 5 MB");
			String submitted = file.getOriginalFilename();
			if (submitted == null || submitted.isBlank()) badRequest("CV filename is required");
			String normalized = submitted.replace('\\', '/');
			String filename = normalized.substring(normalized.lastIndexOf('/') + 1).trim();
			if (filename.isEmpty() || filename.length() > 255) badRequest("Invalid CV filename");
			if (!filename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
				throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "CV must be a PDF");
			}
			try {
				byte[] contents = file.getBytes();
				if (contents.length < PDF_SIGNATURE.length
						|| !Arrays.equals(Arrays.copyOf(contents, PDF_SIGNATURE.length), PDF_SIGNATURE)) {
					throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "CV must be a PDF");
				}
				return new ApplicationSubmission(name, email, phone, recommendation, message, consent,
						positionId, filename, contents, file.getSize());
			} catch (IOException ex) {
				throw new UncheckedIOException("Could not read uploaded CV: " + filename, ex);
			}
		}

		private String requiredText(Map<String, Object> form, String field, int min, int max) {
			Object value = form.get(field);
			if (!(value instanceof String text) || text.isBlank() || text.length() < min || text.length() > max) {
				badRequest("Invalid " + field);
			}
			return (String) form.get(field);
		}

		private String optionalText(Map<String, Object> form, String field, int max) {
			Object value = form.get(field);
			if (value == null) return null;
			if (!(value instanceof String text) || text.length() > max) badRequest("Invalid " + field);
			return (String) value;
		}

		private Integer parsePositionId(Object value) {
			if (value == null || value instanceof String text && text.isBlank()) return null;
			try {
				int id = Integer.parseInt(String.valueOf(value));
				if (id > 0) return id;
			} catch (NumberFormatException ex) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid job_position_id", ex);
			}
			badRequest("Invalid job_position_id");
			return null;
		}
		
		private void badRequest(String message) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
	
}
