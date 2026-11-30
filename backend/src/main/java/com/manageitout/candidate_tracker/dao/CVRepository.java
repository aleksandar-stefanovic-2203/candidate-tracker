package com.manageitout.candidate_tracker.dao;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CVRepository {

	private static final Logger LOGGER = LoggerFactory.getLogger(CVRepository.class);
	private static final Path CV_DIRECTORY = Path.of("uploads").toAbsolutePath().normalize();

	public String store(byte[] contents) {
		String storedFilename = UUID.randomUUID() + ".pdf";
		Path storedFile = CV_DIRECTORY.resolve(storedFilename);
		try {
			Files.createDirectories(CV_DIRECTORY);
			Files.write(
					storedFile,
					contents,
					StandardOpenOption.CREATE_NEW,
					StandardOpenOption.WRITE);
		} catch (IOException exception) {
			try {
				Files.deleteIfExists(storedFile);
			} catch (IOException cleanupException) {
				exception.addSuppressed(cleanupException);
			}
			throw new UncheckedIOException("Could not store uploaded CV", exception);
		}
		return storedFilename;
	}

	public void delete(String storedFilename) throws IOException {
		Path storedFile = resolveStoredFile(storedFilename);
		if (storedFile != null) {
			Files.deleteIfExists(storedFile);
		}
	}

	public void deleteReplaced(String storedFilename) {
		Path storedFile = resolveStoredFile(storedFilename);
		if (storedFile == null) {
			return;
		}
		try {
			Files.deleteIfExists(storedFile);
		} catch (IOException exception) {
			LOGGER.warn("Could not remove replaced CV file {}", storedFile, exception);
		}
	}

	private Path resolveStoredFile(String storedFilename) {
		Path storedFile = CV_DIRECTORY.resolve(storedFilename).normalize();
		return CV_DIRECTORY.equals(storedFile.getParent()) ? storedFile : null;
	}
}
