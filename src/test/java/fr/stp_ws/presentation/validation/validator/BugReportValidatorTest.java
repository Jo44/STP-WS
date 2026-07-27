package fr.stp_ws.presentation.validation.validator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;

/**
 * Bug report validator tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class BugReportValidatorTest {

	private BugReportValidator validator;
	private InputStream logFile;

	/**
	 * Set up test fixtures
	 */
	@BeforeEach
	void setUp() {
		validator = new BugReportValidator();
		logFile = new ByteArrayInputStream("Log content".getBytes());
	}

	/**
	 * Assert that the result has an error for the given field and code
	 *
	 * @param result FieldErrorCollector
	 * @param field  String
	 * @param code   ErrorCode
	 */
	private static void assertHasError(FieldErrorCollector result, String field, ErrorCode code) {
		assertFalse(result.isValid());
		assertTrue(result.getErrors().stream()
				.anyMatch(error -> field.equals(error.getField()) && code.getName().equals(error.getCode())));
	}

	/**
	 * Should accept valid bug report
	 */
	@Test
	@DisplayName("Should accept valid bug report")
	void shouldAcceptValidBugReport() {
		// When
		FieldErrorCollector result = validator.validate(logFile, "application.log", "Unexpected application error");
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should reject missing fields
	 */
	@Test
	@DisplayName("Should reject missing fields")
	void shouldRejectMissingFields() {
		// When
		FieldErrorCollector result = validator.validate(null, null, null);
		// Then
		assertHasError(result, "logFile", ErrorCode.REQUIRED);
		assertHasError(result, "logName", ErrorCode.REQUIRED);
		assertHasError(result, "description", ErrorCode.REQUIRED);
	}

	/**
	 * Should reject unsafe log name
	 */
	@Test
	@DisplayName("Should reject unsafe log name")
	void shouldRejectUnsafeLogName() {
		// When
		FieldErrorCollector result = validator.validate(logFile, "..\\..\\application.log", "Description");
		// Then
		assertHasError(result, "logName", ErrorCode.INVALID_FORMAT);
	}

	/**
	 * Should reject unsupported log extension
	 */
	@Test
	@DisplayName("Should reject unsupported log extension")
	void shouldRejectUnsupportedLogExtension() {
		// When
		FieldErrorCollector result = validator.validate(logFile, "application.exe", "Description");
		// Then
		assertHasError(result, "logName", ErrorCode.INVALID_FORMAT);
	}
}
