package fr.stp_ws.presentation.validation.validator;

import java.io.InputStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.util.Locale;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.validation.ValidationRules;
import fr.stp_ws.presentation.validation.ValidationResult;

/**
 * Bug report validator
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class BugReportValidator {

	private static final int LOG_NAME_MIN_LENGTH = 1;
	private static final int LOG_NAME_MAX_LENGTH = 30;
	private static final int DESCRIPTION_MIN_LENGTH = 1;
	private static final int DESCRIPTION_MAX_LENGTH = 500;

	/**
	 * Constructor
	 */
	public BugReportValidator() {
		super();
	}

	/**
	 * Validate bug report
	 *
	 * @param logFile     InputStream
	 * @param logName     String
	 * @param description String
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validate(InputStream logFile, String logName, String description) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if log file is provided (required)
		if (logFile == null) {
			result.addError("logFile", ErrorCode.REQUIRED, "Log file is required");
		}

		// Check if log name is valid (required)
		isLogNameValid(logName, result);

		// Check if description is valid (required)
		isDescriptionValid(description, result);

		// Return result
		return result;
	}

	/**
	 * Check if log name is valid
	 *
	 * @param value  String
	 * @param result FieldErrorCollector
	 */
	private void isLogNameValid(String value, FieldErrorCollector result) {
		ValidationResult logName = ValidationRules.checkString(value, true, LOG_NAME_MIN_LENGTH, LOG_NAME_MAX_LENGTH);
		if (logName == ValidationResult.REQUIRED) {
			// Required name
			result.addError("logName", ErrorCode.REQUIRED, "Log file name is required");
		} else if (logName == ValidationResult.TOO_LONG) {
			// Too long name
			result.addError("logName", ErrorCode.TOO_LONG, "Log file name must be a maximum of 30 characters");
		} else if (logName == ValidationResult.VALID && !isLogNameSafe(value)) {
			// Invalid format name
			result.addError("logName", ErrorCode.INVALID_FORMAT, "Log file name must be a safe .log or .txt name");
		}
	}

	/**
	 * Check if description is valid
	 *
	 * @param value  String
	 * @param result FieldErrorCollector
	 */
	private void isDescriptionValid(String value, FieldErrorCollector result) {
		ValidationResult description = ValidationRules.checkString(value, true, DESCRIPTION_MIN_LENGTH,
				DESCRIPTION_MAX_LENGTH);
		if (description == ValidationResult.REQUIRED) {
			// Required description
			result.addError("description", ErrorCode.REQUIRED, "Description is required");
		} else if (description == ValidationResult.TOO_LONG) {
			// Too long description
			result.addError("description", ErrorCode.TOO_LONG, "Description must be a maximum of 500 characters");
		}
	}

	/**
	 * Check if log name is safe
	 *
	 * @param value String
	 * @return boolean
	 */
	private boolean isLogNameSafe(String value) {
		boolean safe = false;
		try {
			String lowerValue = value.toLowerCase(Locale.ROOT);
			var fileName = Paths.get(value).getFileName();
			safe = fileName != null && fileName.toString().equals(value)
					&& (lowerValue.endsWith(".log") || lowerValue.endsWith(".txt"));
		} catch (InvalidPathException ipex) {
			safe = false;
		}
		return safe;
	}
}
