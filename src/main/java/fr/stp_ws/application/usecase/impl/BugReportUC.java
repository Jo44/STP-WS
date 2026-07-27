package fr.stp_ws.application.usecase.impl;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.repository.IBugReportRepo;
import fr.stp_ws.application.usecase.inter.IBugReportUC;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.miscellaneous.BugReportResponse;
import jakarta.inject.Inject;

/**
 * Bug report use-cases implementation
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class BugReportUC implements IBugReportUC {

	private static final Logger LOGGER = LogManager.getLogger(BugReportUC.class);
	private static final int LOG_NAME_MAX_LENGTH = 30;
	private static final int DESCRIPTION_MAX_LENGTH = 500;
	private static final long LOG_FILE_MAX_SIZE = 10L * 1024L * 1024L;
	private final IBugReportRepo bugReportRepo;

	/**
	 * Constructor
	 * 
	 * @param bugReportRepo IBugReportRepo
	 */
	@Inject
	public BugReportUC(IBugReportRepo bugReportRepo) {
		super();
		this.bugReportRepo = bugReportRepo;
	}

	/**
	 * Collect bug report
	 *
	 * @param userId      Integer
	 * @param logFile     InputStream
	 * @param logName     String
	 * @param description String
	 * @return BugReportResponse
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public BugReportResponse collectBugReport(Integer userId, InputStream logFile, String logName, String description)
			throws FunctionalException, TechnicalException {
		BugReportResponse bugReportResponse = null;
		Path filePath = null;
		try {
			// Validate report
			validateReport(userId, logFile, logName, description);
			String applicationPath = System.getenv("SAVETHEPLACE");
			if (applicationPath == null || applicationPath.isBlank()) {
				throw new TechnicalException("SAVETHEPLACE environment variable is not configured");
			}
			// Retrieve user report path
			Path reportDirPath = Paths.get(applicationPath, "reports", String.valueOf(userId)).toAbsolutePath()
					.normalize();
			Files.createDirectories(reportDirPath);
			// Generate destination path
			filePath = reportDirPath.resolve(logName).normalize();
			if (!reportDirPath.equals(filePath.getParent())) {
				throw new FunctionalException("Invalid log file name");
			}
			// Save file
			try (OutputStream outputStream = Files.newOutputStream(filePath)) {
				byte[] buffer = new byte[4096];
				int bytesRead;
				long totalBytes = 0;
				while ((bytesRead = logFile.read(buffer)) != -1) {
					totalBytes += bytesRead;
					if (totalBytes > LOG_FILE_MAX_SIZE) {
						throw new FunctionalException("Log file exceeds maximum allowed size");
					}
					outputStream.write(buffer, 0, bytesRead);
				}
			}
			LOGGER.info("New bug report file saved : {}", filePath);
			// Save bug report
			bugReportRepo.add(userId, logName, description);
			LOGGER.info("New bug report added for user ID : {}", userId);
			// Initialize response
			bugReportResponse = new BugReportResponse(true);
		} catch (FunctionalException fex) {
			deleteReport(filePath);
			throw fex;
		} catch (IOException | TechnicalException ex) {
			deleteReport(filePath);
			String message = "Unable to save bug report file";
			LOGGER.error(message, ex);
			throw new TechnicalException(message);
		}
		return bugReportResponse;
	}

	/**
	 * Validate bug report
	 *
	 * @param userId      Integer
	 * @param logFile     InputStream
	 * @param logName     String
	 * @param description String
	 * @throws FunctionalException
	 */
	private void validateReport(Integer userId, InputStream logFile, String logName, String description)
			throws FunctionalException {
		String lowerLogName = logName != null ? logName.toLowerCase(Locale.ROOT) : "";
		boolean invalidUser = userId == null || userId <= 0;
		boolean invalidLogName = logName == null || logName.isBlank() || logName.length() > LOG_NAME_MAX_LENGTH
				|| (!lowerLogName.endsWith(".log") && !lowerLogName.endsWith(".txt"));
		if (!invalidLogName) {
			try {
				Path logPath = Paths.get(logName);
				Path fileName = logPath.getFileName();
				invalidLogName = fileName == null || !fileName.toString().equals(logName);
			} catch (InvalidPathException ipex) {
				invalidLogName = true;
			}
		}
		boolean invalidDescription = description == null || description.isBlank()
				|| description.length() > DESCRIPTION_MAX_LENGTH;
		if (invalidUser || logFile == null || invalidLogName || invalidDescription) {
			throw new FunctionalException("Invalid bug report");
		}
	}

	/**
	 * Delete bug report
	 *
	 * @param filePath Path
	 */
	private void deleteReport(Path filePath) {
		if (filePath != null) {
			try {
				Files.deleteIfExists(filePath);
			} catch (IOException ioex) {
				LOGGER.warn("Unable to delete orphan bug report file : {}", filePath, ioex);
			}
		}
	}
}
