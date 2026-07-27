package fr.stp_ws.presentation.error;

/**
 * Error code enumeration
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public enum ErrorCode {

	/** Business errors */

	// Resource is already associated
	ALREADY_ASSOCIATED,

	// User has already commented on the place
	ALREADY_COMMENTED_PLACE,

	// User has already commented on the placelist
	ALREADY_COMMENTED_PLACELIST,

	// User already exists
	ALREADY_EXIST_USER,

	// Functional operation failed
	FUNCTIONAL_ERROR,

	// Place is invalid
	INVALID_PLACE,

	// Placelist is invalid
	INVALID_PLACELIST,

	// Request is invalid
	INVALID_REQUEST,

	// Token is invalid
	INVALID_TOKEN,

	// Maximum number of photos is reached
	MAX_PHOTOS,

	// Maximum number of places in the placelist is reached
	MAX_PLACES_BY_PLACELIST,

	// Maximum number of places is reached
	MAX_PLACES,

	// Maximum number of placelists is reached
	MAX_PLACELISTS,

	// Resource is not associated
	NOT_ASSOCIATED,

	// Comment does not exist
	NOT_EXIST_COMMENT,

	// Photo does not exist
	NOT_EXIST_PHOTO,

	// Place does not exist
	NOT_EXIST_PLACE,

	// Placelist does not exist
	NOT_EXIST_PLACELIST,

	// User does not exist
	NOT_EXIST_USER,

	// Access to the resource is restricted
	RESTRICTED_ACCESS,

	// Technical operation failed
	TECHNICAL_ERROR,

	// Request is not authorized
	UNAUTHORIZED,

	/** Validation errors */

	// Required value is missing
	REQUIRED,

	// Value is invalid
	INVALID_VALUE,

	// Value format is invalid
	INVALID_FORMAT,

	// Value is outside the allowed range
	OUT_OF_RANGE,

	// Value is shorter than allowed
	TOO_SHORT,

	// Value is longer than allowed
	TOO_LONG,

	// Search area is invalid
	INVALID_AREA_SEARCH,

	// Comment is invalid
	INVALID_COMMENT,

	// Login is invalid
	INVALID_LOGIN,

	// Photo is invalid
	INVALID_PHOTO,

	// Place identifier is invalid
	INVALID_PLACE_ID,

	// Placelist identifier is invalid
	INVALID_PLACELIST_ID,

	// Sign-up is invalid
	INVALID_SIGNUP;

	/* Getter */

	public String getName() {
		return name();
	}
}
