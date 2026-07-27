package fr.stp_ws.presentation.validation.validator;

import java.util.Locale;

import fr.stp_ws.domain.model.dto.resource.request.PlaceCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceUpdateDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.validation.ValidationResult;
import fr.stp_ws.presentation.validation.ValidationRules;

/**
 * Place validator
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlaceValidator {

	private static final double LATITUDE_MIN = -90.00;
	private static final double LATITUDE_MAX = 90.00;
	private static final double LONGITUDE_MIN = -180.00;
	private static final double LONGITUDE_MAX = 180.00;
	private static final int TITLE_MIN_LENGTH = 1;
	private static final int TITLE_MAX_LENGTH = 30;
	private static final int DESCRIPTION_MIN_LENGTH = 0;
	private static final int DESCRIPTION_MAX_LENGTH = 1000;
	private static final int OPENING_HOURS_MIN_LENGTH = 1;
	private static final int OPENING_HOURS_MAX_LENGTH = 30;

	/**
	 * Constructor
	 */
	public PlaceValidator() {
		super();
	}

	/**
	 * Validate creation DTO
	 *
	 * @param place PlaceCreateDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateCreate(PlaceCreateDTO place) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(place, result, true)) {

			// Check if latitude is valid (required)
			isLatitudeValid(place.getLatitude(), result, true);

			// Check if longitude is valid (required)
			isLongitudeValid(place.getLongitude(), result, true);

			// Check if visibility is valid (required)
			isVisibilityValid(place.getVisibility(), result, true);

			// Check if type is valid (required)
			isTypeValid(place.getType(), result, true);

			// Check if title is valid (required)
			isTitleValid(place.getTitle(), result, true);

			// Check if description is valid (optional)
			isDescriptionValid(place.getDescription(), result, false);

			// Check if opening hours is valid (required)
			isOpeningHoursValid(place.getOpeningHours(), result, true);
		}

		// Return result
		return result;
	}

	/**
	 * Validate update DTO
	 *
	 * @param place PlaceUpdateDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateUpdate(PlaceUpdateDTO place) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(place, result, true)) {

			// Check if ID is valid (required)
			isIDValid(place.getId(), result, true);

			// Check if latitude is valid (required)
			isLatitudeValid(place.getLatitude(), result, true);

			// Check if longitude is valid (required)
			isLongitudeValid(place.getLongitude(), result, true);

			// Check if visibility is valid (required)
			isVisibilityValid(place.getVisibility(), result, true);

			// Check if type is valid (required)
			isTypeValid(place.getType(), result, true);

			// Check if title is valid (required)
			isTitleValid(place.getTitle(), result, true);

			// Check if description is valid (optional)
			isDescriptionValid(place.getDescription(), result, false);

			// Check if opening hours is valid (required)
			isOpeningHoursValid(place.getOpeningHours(), result, true);
		}

		// Return result
		return result;
	}

	/**
	 * Check if place DTO is valid
	 * 
	 * @param place    Object
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 * @return boolean
	 */
	private static boolean isDTOValid(Object place, FieldErrorCollector result, boolean required) {
		ValidationResult object = ValidationRules.checkObject(place, required);
		if (object == ValidationResult.REQUIRED) {
			// Required object
			result.addError("object", ErrorCode.REQUIRED, "Place is required");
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
	 * Check if latitude is valid
	 * 
	 * @param value    Double
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isLatitudeValid(Double value, FieldErrorCollector result, boolean required) {
		ValidationResult latitude = ValidationRules.checkDouble(value, required, LATITUDE_MIN, LATITUDE_MAX);
		if (latitude == ValidationResult.REQUIRED) {
			// Required latitude
			result.addError("latitude", ErrorCode.REQUIRED, "Latitude is required");
		} else if (latitude == ValidationResult.INVALID_VALUE) {
			// Invalid latitude
			result.addError("latitude", ErrorCode.INVALID_VALUE, "Latitude must be a valid double");
		} else if (latitude == ValidationResult.OUT_OF_RANGE) {
			// Out of range latitude
			result.addError("latitude", ErrorCode.OUT_OF_RANGE,
					String.format(Locale.ROOT, "Latitude must be between %.2f and %.2f", LATITUDE_MIN, LATITUDE_MAX));
		}
	}

	/**
	 * Check if longitude is valid
	 * 
	 * @param value    Double
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isLongitudeValid(Double value, FieldErrorCollector result, boolean required) {
		ValidationResult longitude = ValidationRules.checkDouble(value, required, LONGITUDE_MIN, LONGITUDE_MAX);
		if (longitude == ValidationResult.REQUIRED) {
			// Required longitude
			result.addError("longitude", ErrorCode.REQUIRED, "Longitude is required");
		} else if (longitude == ValidationResult.INVALID_VALUE) {
			// Invalid longitude
			result.addError("longitude", ErrorCode.INVALID_VALUE, "Longitude must be a valid double");
		} else if (longitude == ValidationResult.OUT_OF_RANGE) {
			// Out of range longitude
			result.addError("longitude", ErrorCode.OUT_OF_RANGE, String.format(Locale.ROOT,
					"Longitude must be between %.2f and %.2f", LONGITUDE_MIN, LONGITUDE_MAX));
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

	/**
	 * Check if opening hours is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isOpeningHoursValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult openingHours = ValidationRules.checkString(value, required, OPENING_HOURS_MIN_LENGTH,
				OPENING_HOURS_MAX_LENGTH);
		if (openingHours == ValidationResult.REQUIRED) {
			// Required opening hours
			result.addError("openingHours", ErrorCode.REQUIRED, "Opening hours is required");
		} else if (openingHours == ValidationResult.INVALID_VALUE) {
			// Invalid opening hours
			result.addError("openingHours", ErrorCode.INVALID_VALUE, "Opening hours must be a valid string");
		} else if (openingHours == ValidationResult.TOO_SHORT) {
			// Too short opening hours
			result.addError("openingHours", ErrorCode.TOO_SHORT, String.format(Locale.ROOT,
					"Opening hours must be at least %d characters long", OPENING_HOURS_MIN_LENGTH));
		} else if (openingHours == ValidationResult.TOO_LONG) {
			// Too long opening hours
			result.addError("openingHours", ErrorCode.TOO_LONG, String.format(Locale.ROOT,
					"Opening hours must be a maximum of %d characters", OPENING_HOURS_MAX_LENGTH));
		} else if (openingHours == ValidationResult.INVALID_FORMAT) {
			// Invalid format opening hours
			result.addError("openingHours", ErrorCode.INVALID_FORMAT, "Opening hours must have a valid pattern");
		}
	}
}
