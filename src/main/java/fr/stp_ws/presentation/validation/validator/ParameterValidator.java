package fr.stp_ws.presentation.validation.validator;

import java.util.Locale;

import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.validation.ValidationRules;
import fr.stp_ws.presentation.validation.ValidationResult;

/**
 * Parameter validator
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class ParameterValidator {

	private static final double LATITUDE_MIN = -90.00;
	private static final double LATITUDE_MAX = 90.00;
	private static final double LONGITUDE_MIN = -180.00;
	private static final double LONGITUDE_MAX = 180.00;

	/**
	 * Constructor
	 */
	public ParameterValidator() {
		super();
	}

	/**
	 * Validate search area
	 * 
	 * @param fromLat  Double
	 * @param toLat    Double
	 * @param fromLong Double
	 * @param toLong   Double
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateAreaSearch(Double fromLat, Double toLat, Double fromLong, Double toLong) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if from latitude is valid (required)
		isLatitudeValid(fromLat, result, true);

		// Check if to latitude is valid (required)
		isLatitudeValid(toLat, result, true);

		// Check if from longitude is valid (required)
		isLongitudeValid(fromLong, result, true);

		// Check if to longitude is valid (required)
		isLongitudeValid(toLong, result, true);

		// Check if area bounds are ordered
		if (result.isValid() && (fromLat > toLat || fromLong > toLong)) {
			result.addError("area", ErrorCode.INVALID_VALUE, "Search area lower bounds must not exceed upper bounds");
		}

		// Return result
		return result;
	}

	/**
	 * Validate entity filters
	 *
	 * @param category String
	 * @param type     String
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateEntityFilters(String category, String type) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if category is valid
		if (EntityCategory.fromValue(category) == null) {
			result.addError("category", ErrorCode.INVALID_VALUE, "Category is not valid");
		}

		// Check if type is valid
		if (EntityType.fromValue(type) == null) {
			result.addError("type", ErrorCode.INVALID_VALUE, "Type is not valid");
		}

		// Return result
		return result;
	}

	/**
	 * Validate ID
	 * 
	 * @param value Integer
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateID(Integer value) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if ID is valid (required)
		isIDValid(value, result, true);

		// Return result
		return result;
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
}
