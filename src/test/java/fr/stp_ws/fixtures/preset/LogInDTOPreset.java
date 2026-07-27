package fr.stp_ws.fixtures.preset;

/**
 * Log in DTO preset
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public enum LogInDTOPreset {

	// Valid login with email and password
	EMAIL_PASSWORD,

	// Valid login with Google token only
	GOOGLE_ONLY,

	// Empty optional login fields
	EMPTY,

	// Invalid optional login fields
	INVALID_EMAIL
}
