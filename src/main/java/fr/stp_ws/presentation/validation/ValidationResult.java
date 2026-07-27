package fr.stp_ws.presentation.validation;

/**
 * Validation result enumeration
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public enum ValidationResult {

	// Valid value
	VALID,

	// Required value is missing
	REQUIRED,

	// Value format is invalid
	INVALID_FORMAT,

	// Value is invalid
	INVALID_VALUE,

	// Value is outside the allowed range
	OUT_OF_RANGE,

	// Value is shorter than allowed
	TOO_SHORT,

	// Value is longer than allowed
	TOO_LONG
}
