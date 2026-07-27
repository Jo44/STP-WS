package fr.stp_ws.presentation.validation.validator;

import java.util.Locale;

import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoDeleteDTO;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.validation.ValidationResult;
import fr.stp_ws.presentation.validation.ValidationRules;

/**
 * Photo validator
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PhotoValidator {

	private static final int URL_MIN_LENGTH = 10;
	private static final int URL_MAX_LENGTH = 1000;
	private static final String URL_PATTERN = "(?i)https?://\\S+\\.(jpg|jpeg|png)(\\?\\S*)?";
	private static final int DESCRIPTION_MIN_LENGTH = 0;
	private static final int DESCRIPTION_MAX_LENGTH = 500;

	/**
	 * Constructor
	 */
	public PhotoValidator() {
		super();
	}

	/**
	 * Validate creation DTO
	 *
	 * @param photo PhotoCreateDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateCreate(PhotoCreateDTO photo) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(photo, result, true)) {

			// Check if URL is valid (required)
			isURLValid(photo.getUrl(), result, true);

			// Check if description is valid (optional)
			isDescriptionValid(photo.getDescription(), result, false);
		}

		// Return result
		return result;
	}

	/**
	 * Validate deletion DTO
	 *
	 * @param photo PhotoDeleteDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateDelete(PhotoDeleteDTO photo) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(photo, result, true)) {

			// Check if ID is valid (required)
			isIDValid(photo.getId(), result, true);
		}

		// Return result
		return result;
	}

	/**
	 * Check if photo DTO is valid
	 * 
	 * @param photo    Object
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 * @return boolean
	 */
	private static boolean isDTOValid(Object photo, FieldErrorCollector result, boolean required) {
		ValidationResult object = ValidationRules.checkObject(photo, required);
		if (object == ValidationResult.REQUIRED) {
			// Required object
			result.addError("object", ErrorCode.REQUIRED, "Photo is required");
			return false;
		}
		return true;
	}

	/**
	 * Check if ID is valid
	 * 
	 * @param value    Integer
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isIDValid(Integer value, FieldErrorCollector result, boolean required) {
		ValidationResult id = ValidationRules.checkInteger(value, required, 1, Integer.MAX_VALUE);
		if (id == ValidationResult.REQUIRED) {
			// Required ID
			result.addError("id", ErrorCode.REQUIRED, "ID is required");
		} else if (id == ValidationResult.INVALID_VALUE) {
			// Invalid ID
			result.addError("id", ErrorCode.INVALID_VALUE, "ID must be a valid integer");
		} else if (id == ValidationResult.OUT_OF_RANGE) {
			// Out of range ID
			result.addError("id", ErrorCode.OUT_OF_RANGE, "ID must be a positive integer");
		}
	}

	/**
	 * Check if URL is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isURLValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult url = ValidationRules.checkString(value, required, URL_MIN_LENGTH, URL_MAX_LENGTH,
				URL_PATTERN);
		if (url == ValidationResult.REQUIRED) {
			// Required URL
			result.addError("url", ErrorCode.REQUIRED, "URL is required");
		} else if (url == ValidationResult.INVALID_VALUE) {
			// Invalid URL
			result.addError("url", ErrorCode.INVALID_VALUE, "URL must be a valid string");
		} else if (url == ValidationResult.TOO_SHORT) {
			// Too short URL
			result.addError("url", ErrorCode.TOO_SHORT,
					String.format(Locale.ROOT, "URL must be at least %d characters long", URL_MIN_LENGTH));
		} else if (url == ValidationResult.TOO_LONG) {
			// Too long URL
			result.addError("url", ErrorCode.TOO_LONG,
					String.format(Locale.ROOT, "URL must be a maximum of %d characters", URL_MAX_LENGTH));
		} else if (url == ValidationResult.INVALID_FORMAT) {
			// Invalid format URL
			result.addError("url", ErrorCode.INVALID_FORMAT, "URL must have a valid pattern");
		}
	}

	/**
	 * Check if description is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isDescriptionValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult description = ValidationRules.checkString(value, required, DESCRIPTION_MIN_LENGTH,
				DESCRIPTION_MAX_LENGTH);
		if (description == ValidationResult.REQUIRED) {
			// Required description
			result.addError("description", ErrorCode.REQUIRED, "Description is required");
		} else if (description == ValidationResult.INVALID_VALUE) {
			// Invalid description
			result.addError("description", ErrorCode.INVALID_VALUE, "Description must be a valid string");
		} else if (description == ValidationResult.TOO_SHORT) {
			// Too short description
			result.addError("description", ErrorCode.TOO_SHORT, String.format(Locale.ROOT,
					"Description must be at least %d characters long", DESCRIPTION_MIN_LENGTH + 1));
		} else if (description == ValidationResult.TOO_LONG) {
			// Too long description
			result.addError("description", ErrorCode.TOO_LONG, String.format(Locale.ROOT,
					"Description must be a maximum of %d characters", DESCRIPTION_MAX_LENGTH));
		} else if (description == ValidationResult.INVALID_FORMAT) {
			// Invalid format description
			result.addError("description", ErrorCode.INVALID_FORMAT, "Description must have a valid pattern");
		}
	}
}
