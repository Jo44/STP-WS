package fr.stp_ws.presentation.validation.validator;

import java.util.Locale;

import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.validation.ValidationResult;
import fr.stp_ws.presentation.validation.ValidationRules;

/**
 * Placelist validator
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlacelistValidator {

	private static final int TITLE_MIN_LENGTH = 1;
	private static final int TITLE_MAX_LENGTH = 30;
	private static final int DESCRIPTION_MIN_LENGTH = 0;
	private static final int DESCRIPTION_MAX_LENGTH = 1000;

	/**
	 * Constructor
	 */
	public PlacelistValidator() {
		super();
	}

	/**
	 * Validate creation DTO
	 *
	 * @param placelist PlacelistCreateDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateCreate(PlacelistCreateDTO placelist) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(placelist, result, true)) {

			// Check if visibility is valid (required)
			isVisibilityValid(placelist.getVisibility(), result, true);

			// Check if type is valid (required)
			isTypeValid(placelist.getType(), result, true);

			// Check if title is valid (required)
			isTitleValid(placelist.getTitle(), result, true);

			// Check if description is valid (optional)
			isDescriptionValid(placelist.getDescription(), result, false);
		}

		// Return result
		return result;
	}

	/**
	 * Validate update DTO
	 *
	 * @param placelist PlacelistUpdateDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateUpdate(PlacelistUpdateDTO placelist) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(placelist, result, true)) {

			// Check if ID is valid (required)
			isIDValid(placelist.getId(), result, true);

			// Check if visibility is valid (required)
			isVisibilityValid(placelist.getVisibility(), result, true);

			// Check if type is valid (required)
			isTypeValid(placelist.getType(), result, true);

			// Check if title is valid (required)
			isTitleValid(placelist.getTitle(), result, true);

			// Check if description is valid (optional)
			isDescriptionValid(placelist.getDescription(), result, false);
		}

		// Return result
		return result;
	}

	/**
	 * Check if placelist DTO is valid
	 * 
	 * @param placelist Object
	 * @param result    FieldErrorCollector
	 * @param required  boolean
	 * @return boolean
	 */
	private static boolean isDTOValid(Object placelist, FieldErrorCollector result, boolean required) {
		ValidationResult object = ValidationRules.checkObject(placelist, required);
		if (object == ValidationResult.REQUIRED) {
			// Required object
			result.addError("object", ErrorCode.REQUIRED, "Placelist is required");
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
	 * Check if visibility is valid
	 * 
	 * @param value    Boolean
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isVisibilityValid(Boolean value, FieldErrorCollector result, boolean required) {
		ValidationResult visibility = ValidationRules.checkObject(value, required);
		if (visibility == ValidationResult.REQUIRED) {
			// Required visibility
			result.addError("visibility", ErrorCode.REQUIRED, "Visibility is required");
		}
	}

	/**
	 * Check if type is valid
	 * 
	 * @param value    EntityType
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isTypeValid(EntityType value, FieldErrorCollector result, boolean required) {
		ValidationResult type = ValidationRules.checkObject(value, required);
		if (type == ValidationResult.REQUIRED) {
			// Required type
			result.addError("type", ErrorCode.REQUIRED, "Type is required");
		}
	}

	/**
	 * Check if title is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isTitleValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult title = ValidationRules.checkString(value, required, TITLE_MIN_LENGTH, TITLE_MAX_LENGTH);
		if (title == ValidationResult.REQUIRED) {
			// Required title
			result.addError("title", ErrorCode.REQUIRED, "Title is required");
		} else if (title == ValidationResult.INVALID_VALUE) {
			// Invalid title
			result.addError("title", ErrorCode.INVALID_VALUE, "Title must be a valid string");
		} else if (title == ValidationResult.TOO_SHORT) {
			// Too short title
			result.addError("title", ErrorCode.TOO_SHORT,
					String.format(Locale.ROOT, "Title must be at least %d characters long", TITLE_MIN_LENGTH));
		} else if (title == ValidationResult.TOO_LONG) {
			// Too long title
			result.addError("title", ErrorCode.TOO_LONG,
					String.format(Locale.ROOT, "Title must be a maximum of %d characters", TITLE_MAX_LENGTH));
		} else if (title == ValidationResult.INVALID_FORMAT) {
			// Invalid format title
			result.addError("title", ErrorCode.INVALID_FORMAT, "Title must have a valid pattern");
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
