package fr.stp_ws.presentation.validation.validator;

import java.util.Locale;

import fr.stp_ws.domain.model.dto.auth.request.LogInDTO;
import fr.stp_ws.domain.model.dto.auth.request.SignUpDTO;
import fr.stp_ws.domain.model.dto.auth.request.TokenDTO;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.validation.ValidationRules;
import fr.stp_ws.presentation.validation.ValidationResult;

/**
 * Authentication validator
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class AuthValidator {

	private static final int NAME_MIN_LENGTH = 3;
	private static final int NAME_MAX_LENGTH = 30;
	private static final int EMAIL_MIN_LENGTH = 6;
	private static final int EMAIL_MAX_LENGTH = 100;
	private static final String EMAIL_PATTERN = "(?i)[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}";
	private static final int PASSWORD_MIN_LENGTH = 12;
	private static final int PASSWORD_MAX_LENGTH = 100;
	private static final int GOOGLE_TOKEN_MIN_LENGTH = 1;
	private static final int GOOGLE_TOKEN_MAX_LENGTH = 4096;
	private static final int TOKEN_MIN_LENGTH = 1;
	private static final int TOKEN_MAX_LENGTH = 1024;

	/**
	 * Constructor
	 */
	public AuthValidator() {
		super();
	}

	/**
	 * Validate signup DTO
	 *
	 * @param signup SignUpDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateSignUp(SignUpDTO signup) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(signup, result, true)) {

			// Check if name is valid (required)
			isNameValid(signup.getName(), result, true);

			// Check if email is valid (required)
			isEmailValid(signup.getEmail(), result, true);

			// Check if password is valid (required)
			isPasswordValid(signup.getPassword(), result, true);
		}

		// Return result
		return result;
	}

	/**
	 * Validate login DTO
	 *
	 * @param login LogInDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateLogIn(LogInDTO login) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(login, result, true)) {

			// Check if email is valid (optional)
			isEmailValid(login.getEmail(), result, false);

			// Check if password is valid (optional)
			isPasswordValid(login.getPassword(), result, false);

			// Check if Google token is valid (optional)
			isGoogleTokenValid(login.getGoogleToken(), result, false);

			// Check if exactly one authentication method is provided
			boolean hasEmail = login.getEmail() != null && !login.getEmail().isBlank();
			boolean hasPassword = login.getPassword() != null && !login.getPassword().isBlank();
			boolean hasGoogleToken = login.getGoogleToken() != null && !login.getGoogleToken().isBlank();
			if ((hasEmail != hasPassword) || (hasGoogleToken == hasEmail)) {
				result.addError("credentials", ErrorCode.INVALID_VALUE,
						"Provide either email and password or a Google token");
			}
		}

		// Return result
		return result;
	}

	/**
	 * Validate token DTO
	 *
	 * @param token TokenDTO
	 * @return FieldErrorCollector
	 */
	public FieldErrorCollector validateToken(TokenDTO token) {

		// Initialize result
		FieldErrorCollector result = new FieldErrorCollector();

		// Check if DTO is valid (required)
		if (isDTOValid(token, result, true)) {

			// Check if token is valid (required)
			isTokenValid(token.getToken(), result, true);
		}

		// Return result
		return result;
	}

	/**
	 * Check if signup DTO is valid
	 * 
	 * @param signup   SignUpDTO
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 * @return boolean
	 */
	private static boolean isDTOValid(SignUpDTO signup, FieldErrorCollector result, boolean required) {
		ValidationResult object = ValidationRules.checkObject(signup, required);
		if (object == ValidationResult.REQUIRED) {
			// Required object
			result.addError("object", ErrorCode.REQUIRED, "Signup is required");
			return false;
		}
		return true;
	}

	/**
	 * Check if login DTO is valid
	 * 
	 * @param login    LogInDTO
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 * @return boolean
	 */
	private static boolean isDTOValid(LogInDTO login, FieldErrorCollector result, boolean required) {
		ValidationResult object = ValidationRules.checkObject(login, required);
		if (object == ValidationResult.REQUIRED) {
			// Required object
			result.addError("object", ErrorCode.REQUIRED, "Login is required");
			return false;
		}
		return true;
	}

	/**
	 * Check if token DTO is valid
	 * 
	 * @param token    TokenDTO
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 * @return boolean
	 */
	private static boolean isDTOValid(TokenDTO token, FieldErrorCollector result, boolean required) {
		ValidationResult object = ValidationRules.checkObject(token, required);
		if (object == ValidationResult.REQUIRED) {
			// Required object
			result.addError("object", ErrorCode.REQUIRED, "Token is required");
			return false;
		}
		return true;
	}

	/**
	 * Check if name is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isNameValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult name = ValidationRules.checkString(value, required, NAME_MIN_LENGTH, NAME_MAX_LENGTH);
		if (name == ValidationResult.REQUIRED) {
			// Required name
			result.addError("name", ErrorCode.REQUIRED, "Name is required");
		} else if (name == ValidationResult.INVALID_VALUE) {
			// Invalid name
			result.addError("name", ErrorCode.INVALID_VALUE, "Name must be a valid string");
		} else if (name == ValidationResult.TOO_SHORT) {
			// Too short name
			result.addError("name", ErrorCode.TOO_SHORT,
					String.format(Locale.ROOT, "Name must be at least %d characters long", NAME_MIN_LENGTH));
		} else if (name == ValidationResult.TOO_LONG) {
			// Too long name
			result.addError("name", ErrorCode.TOO_LONG,
					String.format(Locale.ROOT, "Name must be a maximum of %d characters", NAME_MAX_LENGTH));
		} else if (name == ValidationResult.INVALID_FORMAT) {
			// Invalid format name
			result.addError("name", ErrorCode.INVALID_FORMAT, "Name must have a valid pattern");
		}
	}

	/**
	 * Check if email is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isEmailValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult email = ValidationRules.checkString(value, required, EMAIL_MIN_LENGTH, EMAIL_MAX_LENGTH,
				EMAIL_PATTERN);
		if (email == ValidationResult.REQUIRED) {
			// Required email
			result.addError("email", ErrorCode.REQUIRED, "Email is required");
		} else if (email == ValidationResult.INVALID_VALUE) {
			// Invalid email
			result.addError("email", ErrorCode.INVALID_VALUE, "Email must be a valid string");
		} else if (email == ValidationResult.TOO_SHORT) {
			// Too short email
			result.addError("email", ErrorCode.TOO_SHORT,
					String.format(Locale.ROOT, "Email must be at least %d characters long", EMAIL_MIN_LENGTH));
		} else if (email == ValidationResult.TOO_LONG) {
			// Too long email
			result.addError("email", ErrorCode.TOO_LONG,
					String.format(Locale.ROOT, "Email must be a maximum of %d characters", EMAIL_MAX_LENGTH));
		} else if (email == ValidationResult.INVALID_FORMAT) {
			// Invalid format email
			result.addError("email", ErrorCode.INVALID_FORMAT, "Email must have a valid pattern");
		}
	}

	/**
	 * Check if password is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isPasswordValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult password = ValidationRules.checkString(value, required, PASSWORD_MIN_LENGTH,
				PASSWORD_MAX_LENGTH);
		if (password == ValidationResult.REQUIRED) {
			// Required password
			result.addError("password", ErrorCode.REQUIRED, "Password is required");
		} else if (password == ValidationResult.INVALID_VALUE) {
			// Invalid password
			result.addError("password", ErrorCode.INVALID_VALUE, "Password must be a valid string");
		} else if (password == ValidationResult.TOO_SHORT) {
			// Too short password
			result.addError("password", ErrorCode.TOO_SHORT,
					String.format(Locale.ROOT, "Password must be at least %d characters long", PASSWORD_MIN_LENGTH));
		} else if (password == ValidationResult.TOO_LONG) {
			// Too long password
			result.addError("password", ErrorCode.TOO_LONG,
					String.format(Locale.ROOT, "Password must be a maximum of %d characters", PASSWORD_MAX_LENGTH));
		} else if (password == ValidationResult.INVALID_FORMAT) {
			// Invalid format password
			result.addError("password", ErrorCode.INVALID_FORMAT, "Password must have a valid pattern");
		}
	}

	/**
	 * Check if Google token is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isGoogleTokenValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult googleToken = ValidationRules.checkString(value, required, GOOGLE_TOKEN_MIN_LENGTH,
				GOOGLE_TOKEN_MAX_LENGTH);
		if (googleToken == ValidationResult.REQUIRED) {
			// Required Google token
			result.addError("googleToken", ErrorCode.REQUIRED, "Google token is required");
		} else if (googleToken == ValidationResult.INVALID_VALUE) {
			// Invalid Google token
			result.addError("googleToken", ErrorCode.INVALID_VALUE, "Google token must be a valid string");
		} else if (googleToken == ValidationResult.TOO_SHORT) {
			// Too short Google token
			result.addError("googleToken", ErrorCode.TOO_SHORT, String.format(Locale.ROOT,
					"Google token must be at least %d characters long", GOOGLE_TOKEN_MIN_LENGTH));
		} else if (googleToken == ValidationResult.TOO_LONG) {
			// Too long Google token
			result.addError("googleToken", ErrorCode.TOO_LONG, String.format(Locale.ROOT,
					"Google token must be a maximum of %d characters", GOOGLE_TOKEN_MAX_LENGTH));
		} else if (googleToken == ValidationResult.INVALID_FORMAT) {
			// Invalid format Google token
			result.addError("googleToken", ErrorCode.INVALID_FORMAT, "Google token must have a valid pattern");
		}
	}

	/**
	 * Check if token is valid
	 * 
	 * @param value    String
	 * @param result   FieldErrorCollector
	 * @param required boolean
	 */
	private static void isTokenValid(String value, FieldErrorCollector result, boolean required) {
		ValidationResult token = ValidationRules.checkString(value, required, TOKEN_MIN_LENGTH, TOKEN_MAX_LENGTH);
		if (token == ValidationResult.REQUIRED) {
			// Required token
			result.addError("token", ErrorCode.REQUIRED, "Token is required");
		} else if (token == ValidationResult.INVALID_VALUE) {
			// Invalid token
			result.addError("token", ErrorCode.INVALID_VALUE, "Token must be a valid string");
		} else if (token == ValidationResult.TOO_SHORT) {
			// Too short token
			result.addError("token", ErrorCode.TOO_SHORT,
					String.format(Locale.ROOT, "Token must be at least %d characters long", TOKEN_MIN_LENGTH));
		} else if (token == ValidationResult.TOO_LONG) {
			// Too long token
			result.addError("token", ErrorCode.TOO_LONG,
					String.format(Locale.ROOT, "Token must be a maximum of %d characters", TOKEN_MAX_LENGTH));
		} else if (token == ValidationResult.INVALID_FORMAT) {
			// Invalid format token
			result.addError("token", ErrorCode.INVALID_FORMAT, "Token must have a valid pattern");
		}
	}
}
