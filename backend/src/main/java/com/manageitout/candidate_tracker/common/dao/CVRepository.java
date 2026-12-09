package com.manageitout.candidate_tracker.common.dao;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class CVRepository {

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

	public Optional<byte[]> findContents(String storedFilename) {
		Path storedFile = storedFilename == null ? null : resolveStoredFile(storedFilename);
		if (storedFile == null) {
			return Optional.empty();
		}

		try {
			return Optional.of(Files.readAllBytes(storedFile));
		} catch (NoSuchFileException exception) {
			return Optional.empty();
		} catch (IOException exception) {
			throw new UncheckedIOException("Could not read stored CV", exception);
		}
	}

	public void delete(String storedFilename) throws IOException {
		Path storedFile = resolveStoredFile(storedFilename);
		if (storedFile != null) {
			Files.deleteIfExists(storedFile);
		}
	}

	private Path resolveStoredFile(String storedFilename) {
		Path storedFile = CV_DIRECTORY.resolve(storedFilename).normalize();
		return CV_DIRECTORY.equals(storedFile.getParent()) ? storedFile : null;
	}
}
