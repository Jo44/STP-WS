package fr.stp_ws.presentation.validation.validator;

import java.util.Locale;

import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.CommentDeleteDTO;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.validation.ValidationRules;
import fr.stp_ws.presentation.validation.ValidationResult;

/**
 * Comment validator
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class CommentValidator {

	private static final float RATING_MIN = 0f;
	private static final float RATING_MAX = 5f;
	private static final int MESSAGE_MIN_LENGTH = 1;
	private static final int MESSAGE_MAX_LENGTH = 1000;

	/**
	 * Constructor
	 */
	public CommentValidator() {
		super();
	}

	/**
	 * Validate creation DTO
	 *
	 * @param comment CommentCreateDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateCreate(CommentCreateDTO comment) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(comment, result, true)) {

			// Check if rating is valid (required)
			isRatingValid(comment.getRating(), result, true);

			// Check if message is valid (required)
			isMessageValid(comment.getMessage(), result, true);
		}

		// Return result
		return result;
	}

	/**
	 * Validate deletion DTO
	 *
	 * @param comment CommentDeleteDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateDelete(CommentDeleteDTO comment) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(comment, result, true)) {

			// Check if ID is valid (required)
			isIDValid(comment.getId(), result, true);
		}

		// Return result
		return result;
	}

	/**
	 * Check if comment DTO is valid
	 * 
	 * @param comment  Object
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 * @return boolean
	 */
	private static boolean isDTOValid(Object comment, FieldErrorCollector result, boolean required) {
		ValidationResult object = ValidationRules.checkObject(comment, required);
		if (object == ValidationResult.REQUIRED) {
			// Required object
			result.addError("object", ErrorCode.REQUIRED, "Comment is required");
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
	 * Check if rating is valid
	 * 
	 * @param value    Float
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isRatingValid(Float value, FieldErrorCollector result, boolean required) {
		ValidationResult rating = ValidationRules.checkFloat(value, required, RATING_MIN, RATING_MAX);
		if (rating == ValidationResult.REQUIRED) {
			// Required rating
			result.addError("rating", ErrorCode.REQUIRED, "Rating is required");
		} else if (rating == ValidationResult.INVALID_VALUE) {
			// Invalid rating
			result.addError("rating", ErrorCode.INVALID_VALUE, "Rating must be a valid float");
		} else if (rating == ValidationResult.OUT_OF_RANGE) {
			// Out of range rating
			result.addError("rating", ErrorCode.OUT_OF_RANGE,
					String.format(Locale.ROOT, "Rating must be between %.2f and %.2f", RATING_MIN, RATING_MAX));
		}
	}

	/**
	 * Check if message is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isMessageValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult message = ValidationRules.checkString(value, required, MESSAGE_MIN_LENGTH, MESSAGE_MAX_LENGTH);
		if (message == ValidationResult.REQUIRED) {
			// Required message
			result.addError("message", ErrorCode.REQUIRED, "Message is required");
		} else if (message == ValidationResult.INVALID_VALUE) {
			// Invalid message
			result.addError("message", ErrorCode.INVALID_VALUE, "Message must be a valid string");
		} else if (message == ValidationResult.TOO_SHORT) {
			// Too short message
			result.addError("message", ErrorCode.TOO_SHORT,
					String.format(Locale.ROOT, "Message must be at least %d characters long", MESSAGE_MIN_LENGTH));
		} else if (message == ValidationResult.TOO_LONG) {
			// Too long message
			result.addError("message", ErrorCode.TOO_LONG,
					String.format(Locale.ROOT, "Message must be a maximum of %d characters", MESSAGE_MAX_LENGTH));
		} else if (message == ValidationResult.INVALID_FORMAT) {
			// Invalid format message
			result.addError("message", ErrorCode.INVALID_FORMAT, "Message must have a valid pattern");
		}
	}
}
