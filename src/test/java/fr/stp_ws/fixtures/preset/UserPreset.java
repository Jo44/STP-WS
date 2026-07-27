package fr.stp_ws.fixtures.preset;

/**
 * User preset
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public enum UserPreset {

	// Valid user (email and password)
	DEFAULT,

	// Valid user (Google)
	GOOGLE,

	// Valid tourist office
	TOURIST,

	// Valid other user
	OTHER,

	// Transient user
	TRANSIENT,

	// Transient other user
	OTHER_TRANSIENT,

	// Transient user with a BCrypt secret
	BCRYPT
}
