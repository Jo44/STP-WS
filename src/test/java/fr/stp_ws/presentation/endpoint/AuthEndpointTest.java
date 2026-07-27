package fr.stp_ws.presentation.endpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.application.usecase.inter.IAuthUC;
import fr.stp_ws.domain.exception.AlreadyExistUserException;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.NotExistUserException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.auth.request.LogInDTO;
import fr.stp_ws.domain.model.dto.auth.request.SignUpDTO;
import fr.stp_ws.domain.model.dto.auth.request.TokenDTO;
import fr.stp_ws.domain.model.dto.auth.response.StateDTO;
import fr.stp_ws.domain.model.dto.auth.response.UserDTO;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.LogInDTOPreset;
import fr.stp_ws.fixtures.preset.SignUpDTOPreset;
import fr.stp_ws.fixtures.preset.TokenDTOPreset;
import fr.stp_ws.fixtures.preset.UserDTOPreset;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.validation.validator.AuthValidator;

/**
 * Authentication endpoint tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class AuthEndpointTest {

	private AuthEndpoint authEndpoint;
	private AuthValidator validator;
	private IAuthUC authUC;
	private final SignUpDTO defaultSignUpDTO;
	private final SignUpDTO invalidSignUpDTO;
	private final LogInDTO emailPasswordLogInDTO;
	private final LogInDTO googleLogInDTO;
	private final LogInDTO emptyLogInDTO;
	private final UserDTO userDTO;
	private final UserDTO userWithStptDTO;
	private final TokenDTO defaultTokenDTO;
	private final TokenDTO blankTokenDTO;

	/**
	 * Constructor
	 */
	public AuthEndpointTest() {
		// Initialize test fixtures
		defaultSignUpDTO = TestFixtures.getSignUpDTO(SignUpDTOPreset.DEFAULT);
		invalidSignUpDTO = TestFixtures.getSignUpDTO(SignUpDTOPreset.INVALID);
		emailPasswordLogInDTO = TestFixtures.getLogInDTO(LogInDTOPreset.EMAIL_PASSWORD);
		googleLogInDTO = TestFixtures.getLogInDTO(LogInDTOPreset.GOOGLE_ONLY);
		emptyLogInDTO = TestFixtures.getLogInDTO(LogInDTOPreset.EMPTY);
		userDTO = TestFixtures.getUserDTO(UserDTOPreset.DEFAULT);
		userWithStptDTO = TestFixtures.getUserDTO(UserDTOPreset.NO_JWT);
		defaultTokenDTO = TestFixtures.getTokenDTO(TokenDTOPreset.DEFAULT);
		blankTokenDTO = TestFixtures.getTokenDTO(TokenDTOPreset.BLANK);
	}

	/**
	 * Set up system under test and mocks
	 *
	 * @throws Exception
	 */
	@BeforeEach
	void setUp() throws Exception {
		// Wire mocks into endpoint
		validator = mock(AuthValidator.class);
		authUC = mock(IAuthUC.class);
		authEndpoint = new AuthEndpoint(validator, authUC);
	}

	/**
	 * Creates a FieldErrorCollector with an invalid request error for testing
	 * purposes
	 *
	 * @return FieldErrorCollector
	 */
	private FieldErrorCollector invalidCollector() {
		FieldErrorCollector errors = new FieldErrorCollector();
		errors.addError("request", ErrorCode.INVALID_VALUE, "Invalid request");
		return errors;
	}

	/**
	 * Web service state tests
	 */
	@Nested
	@DisplayName("Web service state tests")
	class StateTests {

		/**
		 * Should return web service state
		 */
		@Test
		@DisplayName("Should return web service state")
		void shouldReturnWebServiceState() {
			// When
			StateDTO response = authEndpoint.getState();
			// Then
			assertNotNull(response);
			assertTrue(response.getOnline());
		}
	}

	/**
	 * Sign up tests
	 */
	@Nested
	@DisplayName("Sign up tests")
	class SignUpTests {

		/**
		 * Should sign up new user successfully
		 */
		@Test
		@DisplayName("Should sign up new user successfully")
		void shouldSignUpNewUserSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateSignUp(defaultSignUpDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.createUserFromCredentials(defaultSignUpDTO.getName(), defaultSignUpDTO.getEmail(),
					defaultSignUpDTO.getPassword())).thenReturn(userDTO);
			// When
			UserDTO response = authEndpoint.signup(defaultSignUpDTO);
			// Then
			assertNotNull(response);
			assertEquals(userDTO, response);
			verify(authUC).createUserFromCredentials(defaultSignUpDTO.getName(), defaultSignUpDTO.getEmail(),
					defaultSignUpDTO.getPassword());
		}

		/**
		 * Should throw exception when email already exists
		 */
		@Test
		@DisplayName("Should throw exception when email already exists")
		void shouldThrowExceptionWhenEmailAlreadyExists() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateSignUp(defaultSignUpDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.createUserFromCredentials(defaultSignUpDTO.getName(), defaultSignUpDTO.getEmail(),
					defaultSignUpDTO.getPassword())).thenThrow(new AlreadyExistUserException("Email already in use"));
			// When & Then
			AlreadyExistUserException alreadyExistException = assertThrows(AlreadyExistUserException.class,
					() -> authEndpoint.signup(defaultSignUpDTO));
			assertNotNull(alreadyExistException.getMessage());
		}

		/**
		 * Should throw exception when signup request is invalid
		 */
		@Test
		@DisplayName("Should throw exception when signup request is invalid")
		void shouldThrowExceptionWhenSignupRequestIsInvalid() {
			// Given
			when(validator.validateSignUp(invalidSignUpDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException functionnalException = assertThrows(FunctionalException.class,
					() -> authEndpoint.signup(invalidSignUpDTO));
			assertNotNull(functionnalException.getMessage());
		}
	}

	/**
	 * Log in tests
	 */
	@Nested
	@DisplayName("Log in tests")
	class LogInTests {

		/**
		 * Should log in user with email and password
		 */
		@Test
		@DisplayName("Should log in user with email and password")
		void shouldLogInUserWithEmailAndPassword() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateLogIn(emailPasswordLogInDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.getUserFromCredentials(emailPasswordLogInDTO.getEmail(), emailPasswordLogInDTO.getPassword(),
					emailPasswordLogInDTO.getGoogleToken())).thenReturn(userDTO);
			// When
			UserDTO response = authEndpoint.login(emailPasswordLogInDTO);
			// Then
			assertNotNull(response);
			assertEquals(userDTO, response);
			verify(authUC).getUserFromCredentials(emailPasswordLogInDTO.getEmail(), emailPasswordLogInDTO.getPassword(),
					emailPasswordLogInDTO.getGoogleToken());
		}

		/**
		 * Should log in user with Google
		 */
		@Test
		@DisplayName("Should log in user with Google")
		void shouldLogInUserWithGoogle() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateLogIn(googleLogInDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.getUserFromCredentials(null, null, googleLogInDTO.getGoogleToken())).thenReturn(userDTO);
			// When
			UserDTO response = authEndpoint.login(googleLogInDTO);
			// Then
			assertNotNull(response);
			assertEquals(userDTO, response);
			verify(authUC).getUserFromCredentials(null, null, googleLogInDTO.getGoogleToken());
		}

		/**
		 * Should throw exception when credentials are invalid
		 */
		@Test
		@DisplayName("Should throw exception when credentials are invalid")
		void shouldThrowExceptionWhenCredentialsAreInvalid() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateLogIn(emailPasswordLogInDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.getUserFromCredentials(emailPasswordLogInDTO.getEmail(), emailPasswordLogInDTO.getPassword(),
					emailPasswordLogInDTO.getGoogleToken()))
					.thenThrow(new NotExistUserException("User does not exist"));
			// When & Then
			NotExistUserException neuex = assertThrows(NotExistUserException.class,
					() -> authEndpoint.login(emailPasswordLogInDTO));
			assertNotNull(neuex.getMessage());
		}

		/**
		 * Should throw exception when login request is invalid
		 */
		@Test
		@DisplayName("Should throw exception when login request is invalid")
		void shouldThrowExceptionWhenLoginRequestIsInvalid() {
			// Given
			when(validator.validateLogIn(emptyLogInDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException functionnalException = assertThrows(FunctionalException.class,
					() -> authEndpoint.login(emptyLogInDTO));
			assertNotNull(functionnalException.getMessage());
		}
	}

	/**
	 * Refresh STPT and JWT tests
	 */
	@Nested
	@DisplayName("Refresh STPT and JWT tests")
	class RefreshTests {

		/**
		 * Should refresh STPT successfully
		 */
		@Test
		@DisplayName("Should refresh STPT successfully")
		void shouldRefreshStptSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateToken(defaultTokenDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.getUserFromRefreshToken(defaultTokenDTO.getToken())).thenReturn(userWithStptDTO);
			// When
			TokenDTO response = authEndpoint.refreshSTPT(defaultTokenDTO);
			// Then
			assertNotNull(response);
			assertEquals(TestConstants.STPT, response.getToken());
			verify(authUC).getUserFromRefreshToken(defaultTokenDTO.getToken());
		}

		/**
		 * Should refresh JWT successfully
		 */
		@Test
		@DisplayName("Should refresh JWT successfully")
		void shouldRefreshJwtSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateToken(defaultTokenDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.generateJWTFromSTPT(defaultTokenDTO.getToken())).thenReturn(TestConstants.JWT);
			// When
			TokenDTO response = authEndpoint.refreshJWT(defaultTokenDTO);
			// Then
			assertNotNull(response);
			assertEquals(TestConstants.JWT, response.getToken());
			verify(authUC).generateJWTFromSTPT(defaultTokenDTO.getToken());
		}

		/**
		 * Should throw exception when token is invalid for STPT refresh
		 */
		@Test
		@DisplayName("Should throw exception when token is invalid for STPT refresh")
		void shouldThrowExceptionWhenTokenIsInvalidForStptRefresh() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateToken(defaultTokenDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.getUserFromRefreshToken(defaultTokenDTO.getToken()))
					.thenThrow(new NotExistUserException("User does not exist"));
			// When & Then
			NotExistUserException neuex = assertThrows(NotExistUserException.class,
					() -> authEndpoint.refreshSTPT(defaultTokenDTO));
			assertNotNull(neuex.getMessage());
		}

		/**
		 * Should throw exception when token is invalid for JWT refresh
		 */
		@Test
		@DisplayName("Should throw exception when token is invalid for JWT refresh")
		void shouldThrowExceptionWhenTokenIsInvalidForJwtRefresh() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateToken(defaultTokenDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.generateJWTFromSTPT(defaultTokenDTO.getToken()))
					.thenThrow(new NotExistUserException("User does not exist"));
			// When & Then
			NotExistUserException neuex = assertThrows(NotExistUserException.class,
					() -> authEndpoint.refreshJWT(defaultTokenDTO));
			assertNotNull(neuex.getMessage());
		}

		/**
		 * Should throw exception when token refresh request is invalid
		 */
		@Test
		@DisplayName("Should throw exception when token refresh request is invalid")
		void shouldThrowExceptionWhenTokenRefreshRequestIsInvalid() {
			// Given
			when(validator.validateToken(blankTokenDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException functionnalException = assertThrows(FunctionalException.class,
					() -> authEndpoint.refreshSTPT(blankTokenDTO));
			assertNotNull(functionnalException.getMessage());
		}
	}

	/**
	 * Log out tests
	 */
	@Nested
	@DisplayName("Log out tests")
	class LogoutTests {

		/**
		 * Should log out user successfully
		 */
		@Test
		@DisplayName("Should log out user successfully")
		void shouldLogOutUserSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateToken(defaultTokenDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.logoutWithRefreshToken(defaultTokenDTO.getToken())).thenReturn(userDTO);
			// When
			UserDTO response = authEndpoint.logout(defaultTokenDTO);
			// Then
			assertNotNull(response);
			assertEquals(userDTO, response);
			verify(authUC).logoutWithRefreshToken(defaultTokenDTO.getToken());
		}

		/**
		 * Should throw exception when refresh token is invalid on logout
		 */
		@Test
		@DisplayName("Should throw exception when refresh token is invalid on logout")
		void shouldThrowExceptionWhenRefreshTokenIsInvalidOnLogout() throws FunctionalException, TechnicalException {
			// Given
			when(validator.validateToken(defaultTokenDTO)).thenReturn(new FieldErrorCollector());
			when(authUC.logoutWithRefreshToken(defaultTokenDTO.getToken()))
					.thenThrow(new NotExistUserException("User does not exist"));
			// When & Then
			NotExistUserException neuex = assertThrows(NotExistUserException.class,
					() -> authEndpoint.logout(defaultTokenDTO));
			assertNotNull(neuex.getMessage());
		}

		/**
		 * Should throw exception when logout request is invalid
		 */
		@Test
		@DisplayName("Should throw exception when logout request is invalid")
		void shouldThrowExceptionWhenLogoutRequestIsInvalid() {
			// Given
			when(validator.validateToken(blankTokenDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException functionnalException = assertThrows(FunctionalException.class,
					() -> authEndpoint.logout(blankTokenDTO));
			assertNotNull(functionnalException.getMessage());
		}
	}
}
