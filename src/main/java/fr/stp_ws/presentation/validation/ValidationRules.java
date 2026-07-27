package fr.stp_ws.presentation.validation;

/**
 * Validation rules
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public final class ValidationRules {

	/**
	 * Constructor
	 */
	public ValidationRules() {
		super();
	}

	/* Object */

	/**
	 * Check if the object is valid
	 * 
	 * @param object   Object
	 * @param required boolean
	 * @return ValidationResult
	 */
	public static ValidationResult checkObject(Object object, boolean required) {
		// The object must not be null if required
		if (object == null && required) {
			// Required object
			return ValidationResult.REQUIRED;
		}
		// Valid object
		return ValidationResult.VALID;
	}

	/* Integer */

	/**
	 * Check if the integer is valid
	 *
	 * @param value Integer
	 * @return ValidationResult
	 */
	public static ValidationResult checkInteger(Integer value) {
		// The integer must be between 0 and MAX_VALUE
		return checkInteger(value, true, 0, Integer.MAX_VALUE);
	}

	/**
	 * Check if the integer is valid
	 *
	 * @param value    Integer
	 * @param required boolean
	 * @return ValidationResult
	 */
	public static ValidationResult checkInteger(Integer value, boolean required) {
		// The integer must be between 0 and MAX_VALUE if required
		return checkInteger(value, required, 0, Integer.MAX_VALUE);
	}

	/**
	 * Check if the integer is valid
	 *
	 * @param value    Integer
	 * @param minValue int
	 * @param maxValue int
	 * @return ValidationResult
	 */
	public static ValidationResult checkInteger(Integer value, int minValue, int maxValue) {
		// The integer must be between minValue and maxValue
		return checkInteger(value, true, minValue, maxValue);
	}

	/**
	 * Check if the integer is valid
	 *
	 * @param value    Integer
	 * @param required boolean
	 * @param minValue int
	 * @param maxValue int
	 * @return ValidationResult
	 */
	public static ValidationResult checkInteger(Integer value, boolean required, int minValue, int maxValue) {
		// The integer must be between minValue and maxValue if required
		if (value == null) {
			// The integer is null
			return required ? ValidationResult.REQUIRED : ValidationResult.VALID;
		}
		// Check bounds configuration
		if (minValue > maxValue) {
			// The integer is invalid
			return ValidationResult.INVALID_VALUE;
		}
		// Check inclusive range
		if (value < minValue || value > maxValue) {
			// The integer is out of range
			return ValidationResult.OUT_OF_RANGE;
		}
		// The integer is valid
		return ValidationResult.VALID;
	}

	/* Float */

	/**
	 * Check if the float is valid
	 *
	 * @param value Float
	 * @return ValidationResult
	 */
	public static ValidationResult checkFloat(Float value) {
		// The float must be between 0f and MAX_VALUE
		return checkFloat(value, true, 0f, Float.MAX_VALUE);
	}

	/**
	 * Check if the float is valid
	 *
	 * @param value    Float
	 * @param required boolean
	 * @return ValidationResult
	 */
	public static ValidationResult checkFloat(Float value, boolean required) {
		// The float must be between 0f and MAX_VALUE if required
		return checkFloat(value, required, 0f, Float.MAX_VALUE);
	}

	/**
	 * Check if the float is valid
	 *
	 * @param value    Float
	 * @param minValue float
	 * @param maxValue float
	 * @return ValidationResult
	 */
	public static ValidationResult checkFloat(Float value, float minValue, float maxValue) {
		// The float must be between minValue and maxValue
		return checkFloat(value, true, minValue, maxValue);
	}

	/**
	 * Check if the float is valid
	 *
	 * @param value    Float
	 * @param required boolean
	 * @param minValue float
	 * @param maxValue float
	 * @return ValidationResult
	 */
	public static ValidationResult checkFloat(Float value, boolean required, float minValue, float maxValue) {
		// The float must be between minValue and maxValue if required
		if (value == null) {
			// The float is null
			return required ? ValidationResult.REQUIRED : ValidationResult.VALID;
		}
		// Check if the float is valid
		if (Float.isNaN(value) || Float.isInfinite(value)) {
			// The float is invalid
			return ValidationResult.INVALID_VALUE;
		}
		// Check bounds configuration
		if (minValue > maxValue) {
			// The float is invalid
			return ValidationResult.INVALID_VALUE;
		}
		// Check inclusive range
		if (value < minValue || value > maxValue) {
			// The float is out of range
			return ValidationResult.OUT_OF_RANGE;
		}
		// The float is valid
		return ValidationResult.VALID;
	}

	/* Double */

	/**
	 * Check if the double is valid
	 *
	 * @param value Double
	 * @return ValidationResult
	 */
	public static ValidationResult checkDouble(Double value) {
		// The double must be between 0.0 and MAX_VALUE
		return checkDouble(value, true, 0.0, Double.MAX_VALUE);
	}

	/**
	 * Check if the double is valid
	 *
	 * @param value    Double
	 * @param required boolean
	 * @return ValidationResult
	 */
	public static ValidationResult checkDouble(Double value, boolean required) {
		// The double must be between 0.0 and MAX_VALUE if required
		return checkDouble(value, required, 0.0, Double.MAX_VALUE);
	}

	/**
	 * Check if the double is valid
	 *
	 * @param value    Double
	 * @param minValue double
	 * @param maxValue double
	 * @return ValidationResult
	 */
	public static ValidationResult checkDouble(Double value, double minValue, double maxValue) {
		// The double must be between minValue and maxValue
		return checkDouble(value, true, minValue, maxValue);
	}

	/**
	 * Check if the double is valid
	 *
	 * @param value    Double
	 * @param required boolean
	 * @param minValue double
	 * @param maxValue double
	 * @return ValidationResult
	 */
	public static ValidationResult checkDouble(Double value, boolean required, double minValue, double maxValue) {
		// The double must be between minValue and maxValue if required
		if (value == null) {
			// The double is null
			return required ? ValidationResult.REQUIRED : ValidationResult.VALID;
		}
		// Check if the double is valid
		if (Double.isNaN(value) || Double.isInfinite(value)) {
			// The double is invalid
			return ValidationResult.INVALID_VALUE;
		}
		// Check bounds configuration
		if (minValue > maxValue) {
			// The double is invalid
			return ValidationResult.INVALID_VALUE;
		}
		// Check inclusive range
		if (value < minValue || value > maxValue) {
			// The double is out of range
			return ValidationResult.OUT_OF_RANGE;
		}
		// The double is valid
		return ValidationResult.VALID;
	}

	/* String */

	/**
	 * Check if the string is valid
	 *
	 * @param value String
	 * @return ValidationResult
	 */
	public static ValidationResult checkString(String value) {
		// The string must contain between 1 and 1000 characters
		return checkString(value, true, 1, 1000, null);
	}

	/**
	 * Check if the string is valid
	 *
	 * @param value    String
	 * @param required boolean
	 * @return ValidationResult
	 */
	public static ValidationResult checkString(String value, boolean required) {
		// The string must contain between 1 and 1000 characters if required
		return checkString(value, required, 1, 1000, null);
	}

	/**
	 * Check if the string is valid
	 *
	 * @param value     String
	 * @param minLength int
	 * @param maxLength int
	 * @return ValidationResult
	 */
	public static ValidationResult checkString(String value, int minLength, int maxLength) {
		// The string must contain between minLength and maxLength characters
		return checkString(value, true, minLength, maxLength, null);
	}

	/**
	 * Check if the string is valid
	 *
	 * @param value     String
	 * @param required  boolean
	 * @param minLength int
	 * @param maxLength int
	 * @return ValidationResult
	 */
	public static ValidationResult checkString(String value, boolean required, int minLength, int maxLength) {
		// The string must contain between minLength and maxLength characters if
		// required
		return checkString(value, required, minLength, maxLength, null);
	}

	/**
	 * Check if the string is valid
	 *
	 * @param value     String
	 * @param required  boolean
	 * @param minLength int
	 * @param maxLength int
	 * @param pattern   String
	 * @return ValidationResult
	 */
	public static ValidationResult checkString(String value, boolean required, int minLength, int maxLength,
			String pattern) {
		// The string must contain between minLength and maxLength characters and match
		// pattern if required
		if (value == null || value.isBlank()) {
			// The string is null or blank
			return required ? ValidationResult.REQUIRED : ValidationResult.VALID;
		}
		// Check bounds configuration
		if (minLength > maxLength) {
			// The string is invalid
			return ValidationResult.INVALID_VALUE;
		}
		// Check minimum length
		if (value.length() < minLength) {
			// The string is too short
			return ValidationResult.TOO_SHORT;
		}
		// Check maximum length
		if (value.length() > maxLength) {
			// The string is too long
			return ValidationResult.TOO_LONG;
		}
		// Check pattern
		if (pattern != null && !value.matches(pattern)) {
			// The string does not match the pattern
			return ValidationResult.INVALID_FORMAT;
		}
		// The string is valid
		return ValidationResult.VALID;
	}
}
