package com.manageitout.candidate_tracker.verification;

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

import com.manageitout.candidate_tracker.dao.JobPositionRepository;
import com.manageitout.candidate_tracker.models.JobPosition;

@Component
public class ApplicationVerification {

	private static final long MAX_CV_SIZE_BYTES = 5L * 1024 * 1024;
	private static final byte[] PDF_SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);
	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

	private final JobPositionRepository jobPositionRepository;

	public ApplicationVerification(JobPositionRepository jobPositionRepository) {
		this.jobPositionRepository = jobPositionRepository;
	}

	public VerifiedApplication verifyApplication(Map<String, Object> form) {
		String name = requiredText(form, "name", 2, 100);
		String email = requiredText(form, "email", 1, 254);
		if (!EMAIL_PATTERN.matcher(email).matches()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email address");
		}
		String phoneNumber = requiredText(form, "phone_number", 6, 20);
		String recommendation = requiredText(form, "recommendation", 2, 100);
		String message = optionalText(form, "message", 1000);
		OffsetDateTime consentGivenAt = parseConsentTime(form.get("consent_given_at"));
		Integer jobPositionId = parseOptionalJobPositionId(form.get("job_position_id"));
		JobPosition jobPosition = null;
		if (jobPositionId != null) {
			jobPosition = jobPositionRepository.findById(jobPositionId)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job position not found"));
			if (!jobPosition.isActive()) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job position is inactive");
			}
		}
		return new VerifiedApplication(
				name,
				email,
				phoneNumber,
				recommendation,
				message,
				consentGivenAt,
				jobPosition);
	}

	public VerifiedCv verifyCv(MultipartFile cv) {
		String originalFilename = getOriginalFilename(cv);
		try {
			byte[] contents = cv.getBytes();
			if (contents.length < PDF_SIGNATURE.length
					|| !Arrays.equals(Arrays.copyOf(contents, PDF_SIGNATURE.length), PDF_SIGNATURE)) {
				throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "CV must be a PDF");
			}
			return new VerifiedCv(originalFilename, cv.getSize(), contents);
		} catch (IOException exception) {
			throw new UncheckedIOException("Could not read uploaded CV: " + originalFilename, exception);
		}
	}

	private String requiredText(Map<String, Object> form, String field, int minLength, int maxLength) {
		Object value = form.get(field);
		if (!(value instanceof String text)
				|| text.isBlank()
				|| text.length() < minLength
				|| text.length() > maxLength) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field);
		}
		return text;
	}

	private String optionalText(Map<String, Object> form, String field, int maxLength) {
		Object value = form.get(field);
		if (value == null) {
			return null;
		}
		if (!(value instanceof String text) || text.length() > maxLength) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field);
		}
		return text;
	}

	private OffsetDateTime parseConsentTime(Object value) {
		if (!(value instanceof String text)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "consent_given_at is required");
		}
		try {
			return OffsetDateTime.parse(text);
		} catch (java.time.format.DateTimeParseException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid consent_given_at", exception);
		}
	}

	private Integer parseOptionalJobPositionId(Object value) {
		if (value == null || (value instanceof String text && text.isBlank())) {
			return null;
		}
		try {
			int id = Integer.parseInt(String.valueOf(value));
			if (id > 0) {
				return id;
			}
		} catch (NumberFormatException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid job_position_id", exception);
		}
		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid job_position_id");
	}

	private String getOriginalFilename(MultipartFile cv) {
		if (cv.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CV file is required");
		}
		if (cv.getSize() > MAX_CV_SIZE_BYTES) {
			throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "CV must not exceed 5 MB");
		}
		String submittedName = cv.getOriginalFilename();
		if (submittedName == null || submittedName.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CV filename is required");
		}
		String normalizedName = submittedName.replace('\\', '/');
		String filename = normalizedName.substring(normalizedName.lastIndexOf('/') + 1).trim();
		if (filename.isEmpty() || filename.length() > 255) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid CV filename");
		}
		if (!filename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
			throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "CV must be a PDF");
		}
		return filename;
	}

	public record VerifiedApplication(
			String name,
			String email,
			String phoneNumber,
			String recommendation,
			String message,
			OffsetDateTime consentGivenAt,
			JobPosition jobPosition) {
	}

	public record VerifiedCv(String originalFilename, long sizeBytes, byte[] contents) {
	}
}
