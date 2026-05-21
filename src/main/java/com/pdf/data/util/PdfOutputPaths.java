package com.pdf.data.util;

import com.pdf.data.config.PdfProperties;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class PdfOutputPaths {

	private PdfOutputPaths() {
	}

	public static ResolvedPaths resolve(PdfProperties properties) {
		try {
			Path directory = Path.of(properties.outputDirectory()).toAbsolutePath().normalize();
			Files.createDirectories(directory);

			String timestamp = LocalDateTime.now()
					.format(DateTimeFormatter.ofPattern(properties.timestampPattern()));
			String baseName = properties.outputFilePrefix() + "_" + timestamp;

			Path outputFile = directory.resolve(baseName + properties.outputFileExtension());
			Path tempFile = directory.resolve(baseName + properties.tempFileSuffix());
			return new ResolvedPaths(directory, tempFile, outputFile);
		} catch (Exception ex) {
			throw new IllegalStateException("Unable to prepare output directory", ex);
		}
	}

	public record ResolvedPaths(Path directory, Path tempFile, Path outputFile) {
	}
}
