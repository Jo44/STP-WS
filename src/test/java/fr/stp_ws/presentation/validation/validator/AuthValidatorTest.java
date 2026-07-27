package fr.stp_ws.presentation.validation.validator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.model.dto.auth.request.LogInDTO;
import fr.stp_ws.domain.model.dto.auth.request.SignUpDTO;
import fr.stp_ws.domain.model.dto.auth.request.TokenDTO;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.LogInDTOPreset;
import fr.stp_ws.fixtures.preset.SignUpDTOPreset;
import fr.stp_ws.fixtures.preset.TokenDTOPreset;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;

/**
 * Authentication validator tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class AuthValidatorTest {

	private AuthValidator validator;
	private final SignUpDTO validSignUpDTO;
	private final SignUpDTO invalidSignUpDTO;
	private final LogInDTO emailPasswordLogInDTO;
	private final LogInDTO googleLogInDTO;
	private final LogInDTO emptyLogInDTO;
	private final LogInDTO invalidEmailLogInDTO;
	private final TokenDTO validTokenDTO;
	private final TokenDTO blankTokenDTO;

	/**
	 * Constructor
	 */
	public AuthValidatorTest() {
		// Initialize test fixtures
		validSignUpDTO = TestFixtures.getSignUpDTO(SignUpDTOPreset.DEFAULT);
		invalidSignUpDTO = TestFixtures.getSignUpDTO(SignUpDTOPreset.INVALID);
		emailPasswordLogInDTO = TestFixtures.getLogInDTO(LogInDTOPreset.EMAIL_PASSWORD);
		googleLogInDTO = TestFixtures.getLogInDTO(LogInDTOPreset.GOOGLE_ONLY);
		emptyLogInDTO = TestFixtures.getLogInDTO(LogInDTOPreset.EMPTY);
		invalidEmailLogInDTO = TestFixtures.getLogInDTO(LogInDTOPreset.INVALID_EMAIL);
		validTokenDTO = TestFixtures.getTokenDTO(TokenDTOPreset.DEFAULT);
		blankTokenDTO = TestFixtures.getTokenDTO(TokenDTOPreset.BLANK);
	}

	/**
	 * Set up system under test
	 */
	@BeforeEach
	void setUp() {
		validator = new AuthValidator();
	}

	/**
	 * Assert that the result has an error for the given field and code
	 * 
	 * @param result FieldErrorCollector
	 * @param field  String
	 * @param code   ErrorCode
	 */
	private static void assertHasError(FieldErrorCollector result, String field, ErrorCode code) {
		assertFalse(result.isValid());
		assertTrue(result.getErrors().stream()
				.anyMatch(error -> field.equals(error.getField()) && code.getName().equals(error.getCode())));
	}

	/**
	 * Sign up validation
	 */
	@Nested
	@DisplayName("Sign up validation")
	class SignUpValidation {

		/**
		 * Should accept valid signup
		 */
		@Test
		@DisplayName("Should accept valid signup")
		void shouldAcceptValidSignup() {
			// When
			FieldErrorCollector result = validator.validateSignUp(validSignUpDTO);
			// Then
			assertTrue(result.isValid());
		}

		/**
		 * Should reject null signup
		 */
		@Test
		@DisplayName("Should reject null signup")
		void shouldRejectNullSignup() {
			// When
			FieldErrorCollector result = validator.validateSignUp(null);
			// Then
			assertHasError(result, "object", ErrorCode.REQUIRED);
		}

		/**
		 * Should reject signup with invalid fields
		 */
		@Test
		@DisplayName("Should reject signup with invalid fields")
		void shouldRejectSignupWithInvalidFields() {
			// When
			FieldErrorCollector result = validator.validateSignUp(invalidSignUpDTO);
			// Then
			assertHasError(result, "name", ErrorCode.TOO_SHORT);
			assertHasError(result, "email", ErrorCode.INVALID_FORMAT);
			assertHasError(result, "password", ErrorCode.REQUIRED);
		}

		/**
		 * Should reject signup with short password
		 */
		@Test
		@DisplayName("Should reject signup with short password")
		void shouldRejectSignupWithShortPassword() {
			// Given
			SignUpDTO signup = new SignUpDTO("Valid name", "valid@email.com", "too-short");
			// When
			FieldErrorCollector result = validator.validateSignUp(signup);
			// Then
			assertHasError(result, "password", ErrorCode.TOO_SHORT);
		}
	}

	/**
	 * Login validation
	 */
	@Nested
	@DisplayName("Login validation")
	class LoginValidation {

		/**
		 * Should accept login with email and password
		 */
		@Test
		@DisplayName("Should accept login with email and password")
		void shouldAcceptLoginWithEmailAndPassword() {
			// When
			FieldErrorCollector result = validator.validateLogIn(emailPasswordLogInDTO);
			// Then
			assertTrue(result.isValid());
		}

		/**
		 * Should accept login with Google token only
		 */
		@Test
		@DisplayName("Should accept login with Google token only")
		void shouldAcceptLoginWithGoogleTokenOnly() {
			// When
			FieldErrorCollector result = validator.validateLogIn(googleLogInDTO);
			// Then
			assertTrue(result.isValid());
		}

		/**
		 * Should reject login without credentials
		 */
		@Test
		@DisplayName("Should reject login without credentials")
		void shouldRejectLoginWithoutCredentials() {
			// When
			FieldErrorCollector result = validator.validateLogIn(emptyLogInDTO);
			// Then
			assertHasError(result, "credentials", ErrorCode.INVALID_VALUE);
		}

		/**
		 * Should reject null login
		 */
		@Test
		@DisplayName("Should reject null login")
		void shouldRejectNullLogin() {
			// When
			FieldErrorCollector result = validator.validateLogIn(null);
			// Then
			assertHasError(result, "object", ErrorCode.REQUIRED);
		}

		/**
		 * Should reject login with invalid optional fields
		 */
		@Test
		@DisplayName("Should reject login with invalid optional fields")
		void shouldRejectLoginWithInvalidOptionalFields() {
			// When
			FieldErrorCollector result = validator.validateLogIn(invalidEmailLogInDTO);
			// Then
			assertHasError(result, "email", ErrorCode.INVALID_FORMAT);
		}
	}

	/**
	 * Token validation
	 */
	@Nested
	@DisplayName("Token validation")
	class TokenValidation {

		/**
		 * Should accept valid token
		 */
		@Test
		@DisplayName("Should accept valid token")
		void shouldAcceptValidToken() {
			// When
			FieldErrorCollector result = validator.validateToken(validTokenDTO);
			// Then
			assertTrue(result.isValid());
		}

		/**
		 * Should accept a signed token longer than 255 characters
		 */
		@Test
		@DisplayName("Should accept a signed token longer than 255 characters")
		void shouldAcceptLongSignedToken() {
			// Given
			TokenDTO longToken = new TokenDTO("a".repeat(512));
			// When
			FieldErrorCollector result = validator.validateToken(longToken);
			// Then
			assertTrue(result.isValid());
		}

		/**
		 * Should reject null token object
		 */
		@Test
		@DisplayName("Should reject null token object")
		void shouldRejectNullTokenObject() {
			// When
			FieldErrorCollector result = validator.validateToken(null);
			// Then
			assertHasError(result, "object", ErrorCode.REQUIRED);
		}

		/**
		 * Should reject blank token value
		 */
		@Test
		@DisplayName("Should reject blank token value")
		void shouldRejectBlankTokenValue() {
			// When
			FieldErrorCollector result = validator.validateToken(blankTokenDTO);
			// Then
			assertHasError(result, "token", ErrorCode.REQUIRED);
		}
	}
}
