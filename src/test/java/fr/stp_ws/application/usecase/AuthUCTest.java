package fr.stp_ws.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.application.mapper.UserMapper;
import fr.stp_ws.application.repository.IUserRepo;
import fr.stp_ws.application.security.ITokenService;
import fr.stp_ws.application.usecase.impl.AuthUC;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.InvalidTokenException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.auth.response.UserDTO;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.UserDTOPreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Authentication use-cases tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class AuthUCTest {

	@InjectMocks
	private AuthUC authUC;
	@Mock
	private ITokenService mockTokenService;
	@Mock
	private IUserRepo mockUserRepo;
	@Mock
	private UserMapper mockUserMapper;

	private User testUser;
	private UserDTO testUserDTO;
	private UserDTO testUserDTOEmpty;
	private UserDTO testUserDTONoJWT;

	/**
	 * Constructor
	 */
	public AuthUCTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testUserDTO = TestFixtures.getUserDTO(UserDTOPreset.DEFAULT);
		testUserDTOEmpty = TestFixtures.getUserDTO(UserDTOPreset.EMPTY);
		testUserDTONoJWT = TestFixtures.getUserDTO(UserDTOPreset.NO_JWT);
	}

	/**
	 * Get user by ID tests
	 */
	@Nested
	@DisplayName("Get user by ID tests")
	class GetUserByIDTests {

		/**
		 * Should return a user by ID
		 */
		@Test
		@DisplayName("Should return a user by ID")
		void shouldReturnUserById() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(TestConstants.ID)).thenReturn(testUser);
			when(mockUserMapper.toDTO(testUser, null, null, null)).thenReturn(testUserDTOEmpty);
			// When
			UserDTO userDTO = authUC.getUserFromID(TestConstants.ID);
			// Then
			assertNotNull(userDTO);
			assertEquals(TestConstants.NAME, userDTO.getName());
			assertEquals(TestConstants.EMAIL, userDTO.getEmail());
			assertFalse(userDTO.getTourist());
			assertNull(userDTO.getRefreshToken());
			assertNull(userDTO.getStpt());
			assertNull(userDTO.getJwt());
			verify(mockUserRepo).getById(TestConstants.ID);
			verify(mockUserMapper).toDTO(testUser, null, null, null);
		}

		/**
		 * Should throw exception when ID is invalid
		 */
		@Test
		@DisplayName("Should throw exception when ID is invalid")
		void shouldThrowExceptionWhenIdIsInvalid() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(TestConstants.INVALID_ID)).thenThrow(new FunctionalException("Invalid ID"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> authUC.getUserFromID(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Get user by credentials tests
	 */
	@Nested
	@DisplayName("Get user by credentials tests")
	class GetUserByCredentialsTests {

		/**
		 * Should return user by email and password
		 */
		@Test
		@DisplayName("Should return user by email and password")
		void shouldReturnUserByEmailAndPassword() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getByCredentials(TestConstants.EMAIL, TestConstants.SECRET, null)).thenReturn(testUser);
			when(mockTokenService.generateSTPT(testUser)).thenReturn(TestConstants.STPT);
			when(mockTokenService.generateJWT(testUser)).thenReturn(TestConstants.JWT);
			when(mockUserMapper.toDTO(testUser, TestConstants.REFRESH_TOKEN, TestConstants.STPT, TestConstants.JWT))
					.thenReturn(testUserDTO);
			// When
			UserDTO userDTO = authUC.getUserFromCredentials(TestConstants.EMAIL, TestConstants.SECRET, null);
			// Then
			assertNotNull(userDTO);
			assertEquals(TestConstants.NAME, userDTO.getName());
			assertEquals(TestConstants.EMAIL, userDTO.getEmail());
			assertEquals(TestConstants.REFRESH_TOKEN, userDTO.getRefreshToken());
			assertEquals(TestConstants.STPT, userDTO.getStpt());
			assertEquals(TestConstants.JWT, userDTO.getJwt());
			verify(mockUserRepo).getByCredentials(TestConstants.EMAIL, TestConstants.SECRET, null);
			verify(mockTokenService).generateSTPT(testUser);
			verify(mockTokenService).generateJWT(testUser);
		}

		/**
		 * Should return user by Google token
		 */
		@Test
		@DisplayName("Should return user by Google token")
		void shouldReturnUserByGoogleToken() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getByCredentials(null, null, TestConstants.SECRET)).thenReturn(testUser);
			when(mockTokenService.generateSTPT(testUser)).thenReturn(TestConstants.STPT);
			when(mockTokenService.generateJWT(testUser)).thenReturn(TestConstants.JWT);
			when(mockUserMapper.toDTO(testUser, TestConstants.REFRESH_TOKEN, TestConstants.STPT, TestConstants.JWT))
					.thenReturn(testUserDTO);
			// When
			UserDTO userDTO = authUC.getUserFromCredentials(null, null, TestConstants.SECRET);
			// Then
			assertNotNull(userDTO);
			assertEquals(TestConstants.NAME, userDTO.getName());
			assertEquals(TestConstants.EMAIL, userDTO.getEmail());
			assertEquals(TestConstants.REFRESH_TOKEN, userDTO.getRefreshToken());
			assertEquals(TestConstants.STPT, userDTO.getStpt());
			assertEquals(TestConstants.JWT, userDTO.getJwt());
			verify(mockUserRepo).getByCredentials(null, null, TestConstants.SECRET);
			verify(mockTokenService).generateSTPT(testUser);
			verify(mockTokenService).generateJWT(testUser);
		}

		/**
		 * Should throw exception when credentials are invalid
		 */
		@Test
		@DisplayName("Should throw exception when credentials are invalid")
		void shouldThrowExceptionWhenCredentialsAreInvalid() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getByCredentials(TestConstants.EMAIL, TestConstants.SECRET, null))
					.thenThrow(new FunctionalException("Invalid credentials"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> authUC.getUserFromCredentials(TestConstants.EMAIL, TestConstants.SECRET, null));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Get user by refresh token tests
	 */
	@Nested
	@DisplayName("Get user by refresh token tests")
	class GetUserByRefreshTokenTests {

		/**
		 * Should return user
		 */
		@Test
		@DisplayName("Should return user")
		void shouldReturnUser() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getByRefreshToken(TestConstants.REFRESH_TOKEN)).thenReturn(testUser);
			when(mockTokenService.generateSTPT(testUser)).thenReturn(TestConstants.STPT);
			when(mockUserMapper.toDTO(testUser, TestConstants.REFRESH_TOKEN, TestConstants.STPT, null))
					.thenReturn(testUserDTONoJWT);
			// When
			UserDTO userDTO = authUC.getUserFromRefreshToken(TestConstants.REFRESH_TOKEN);
			// Then
			assertNotNull(userDTO);
			assertEquals(TestConstants.NAME, userDTO.getName());
			assertEquals(TestConstants.EMAIL, userDTO.getEmail());
			assertEquals(TestConstants.REFRESH_TOKEN, userDTO.getRefreshToken());
			assertEquals(TestConstants.STPT, userDTO.getStpt());
			verify(mockUserRepo).getByRefreshToken(TestConstants.REFRESH_TOKEN);
			verify(mockTokenService).generateSTPT(testUser);
		}

		/**
		 * Should throw exception when refresh token is invalid
		 */
		@Test
		@DisplayName("Should throw exception when refresh token is invalid")
		void shouldThrowExceptionWhenRefreshTokenIsInvalid() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getByRefreshToken("invalid.token"))
					.thenThrow(new FunctionalException("Invalid refresh token"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> authUC.getUserFromRefreshToken("invalid.token"));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Create user tests
	 */
	@Nested
	@DisplayName("Create user tests")
	class CreateUserTests {

		/**
		 * Should create new user
		 */
		@Test
		@DisplayName("Should create new user")
		void shouldCreateNewUser() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.add(TestConstants.NAME, TestConstants.EMAIL, TestConstants.SECRET)).thenReturn(testUser);
			when(mockTokenService.generateSTPT(testUser)).thenReturn(TestConstants.STPT);
			when(mockTokenService.generateJWT(testUser)).thenReturn(TestConstants.JWT);
			when(mockUserMapper.toDTO(testUser, TestConstants.REFRESH_TOKEN, TestConstants.STPT, TestConstants.JWT))
					.thenReturn(testUserDTO);
			// When
			UserDTO userDTO = authUC.createUserFromCredentials(TestConstants.NAME, TestConstants.EMAIL,
					TestConstants.SECRET);
			// Then
			assertNotNull(userDTO);
			assertEquals(TestConstants.NAME, userDTO.getName());
			assertEquals(TestConstants.EMAIL, userDTO.getEmail());
			assertEquals(TestConstants.REFRESH_TOKEN, userDTO.getRefreshToken());
			assertEquals(TestConstants.STPT, userDTO.getStpt());
			assertEquals(TestConstants.JWT, userDTO.getJwt());
			verify(mockUserRepo).add(TestConstants.NAME, TestConstants.EMAIL, TestConstants.SECRET);
			verify(mockTokenService).generateSTPT(testUser);
			verify(mockTokenService).generateJWT(testUser);
		}

		/**
		 * Should throw exception when user already exists
		 */
		@Test
		@DisplayName("Should throw exception when user already exists")
		void shouldThrowExceptionWhenUserAlreadyExists() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.add(TestConstants.NAME, TestConstants.EMAIL, TestConstants.SECRET))
					.thenThrow(new FunctionalException("User already exists"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class, () -> authUC
					.createUserFromCredentials(TestConstants.NAME, TestConstants.EMAIL, TestConstants.SECRET));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Log out user tests
	 */
	@Nested
	@DisplayName("Log out user tests")
	class LogoutUserTests {

		/**
		 * Should log out user
		 */
		@Test
		@DisplayName("Should log out user")
		void shouldLogoutUser() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.update(TestConstants.REFRESH_TOKEN)).thenReturn(testUser);
			when(mockUserMapper.toDTO(testUser, null, null, null)).thenReturn(testUserDTOEmpty);
			// When
			UserDTO userDTO = authUC.logoutWithRefreshToken(TestConstants.REFRESH_TOKEN);
			// Then
			assertNotNull(userDTO);
			assertEquals(TestConstants.NAME, userDTO.getName());
			verify(mockUserRepo).update(TestConstants.REFRESH_TOKEN);
			verify(mockUserMapper).toDTO(testUser, null, null, null);
		}

		/**
		 * Should throw exception when refresh token is invalid
		 */
		@Test
		@DisplayName("Should throw exception when refresh token is invalid")
		void shouldThrowExceptionWhenRefreshTokenIsInvalid() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.update("invalid.token")).thenThrow(new FunctionalException("Invalid refresh token"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> authUC.logoutWithRefreshToken("invalid.token"));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Generate STPT tests
	 */
	@Nested
	@DisplayName("Generate STPT tests")
	class GenerateSTPTTests {

		/**
		 * Should generate new STPT
		 */
		@Test
		@DisplayName("Should generate new STPT")
		void shouldGenerateNewSTPT() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getByRefreshToken(TestConstants.REFRESH_TOKEN)).thenReturn(testUser);
			when(mockTokenService.generateSTPT(testUser)).thenReturn(TestConstants.STPT);
			// When
			String stpt = authUC.generateSTPTFromRefreshToken(TestConstants.REFRESH_TOKEN);
			// Then
			assertEquals(TestConstants.STPT, stpt);
			verify(mockUserRepo).getByRefreshToken(TestConstants.REFRESH_TOKEN);
			verify(mockTokenService).generateSTPT(testUser);
		}

		/**
		 * Should throw exception when refresh token is invalid
		 */
		@Test
		@DisplayName("Should throw exception when refresh token is invalid")
		void shouldThrowExceptionWhenRefreshTokenIsInvalid() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getByRefreshToken("invalid.token"))
					.thenThrow(new FunctionalException("Invalid refresh token"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> authUC.generateSTPTFromRefreshToken("invalid.token"));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Generate JWT tests
	 */
	@Nested
	@DisplayName("Generate JWT tests")
	class GenerateJWTTests {

		/**
		 * Should generate new JWT
		 */
		@Test
		@DisplayName("Should generate new JWT")
		void shouldGenerateNewJWT() throws FunctionalException, TechnicalException {
			// Given
			when(mockTokenService.getIDFromSTPT(TestConstants.STPT)).thenReturn(TestConstants.ID);
			when(mockUserRepo.getById(TestConstants.ID)).thenReturn(testUser);
			when(mockTokenService.generateJWT(testUser)).thenReturn(TestConstants.JWT);
			// When
			String jwt = authUC.generateJWTFromSTPT(TestConstants.STPT);
			// Then
			assertEquals(TestConstants.JWT, jwt);
			verify(mockTokenService).getIDFromSTPT(TestConstants.STPT);
			verify(mockUserRepo).getById(TestConstants.ID);
			verify(mockTokenService).generateJWT(testUser);
		}

		/**
		 * Should throw exception when STPT is invalid
		 */
		@Test
		@DisplayName("Should throw exception when STPT is invalid")
		void shouldThrowExceptionWhenStptIsInvalid() throws FunctionalException, TechnicalException {
			// Given
			when(mockTokenService.getIDFromSTPT("invalid.stpt")).thenThrow(new FunctionalException("Invalid STPT"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> authUC.generateJWTFromSTPT("invalid.stpt"));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should reject STPT when user session is inactive
		 */
		@Test
		@DisplayName("Should reject STPT when user session is inactive")
		void shouldRejectStptWhenUserSessionIsInactive() throws FunctionalException, TechnicalException {
			// Given
			testUser.setRefreshToken(null);
			testUser.setRefreshTokenExpiry(null);
			when(mockTokenService.getIDFromSTPT(TestConstants.STPT)).thenReturn(TestConstants.ID);
			when(mockUserRepo.getById(TestConstants.ID)).thenReturn(testUser);
			// When & Then
			InvalidTokenException itex = assertThrows(InvalidTokenException.class,
					() -> authUC.generateJWTFromSTPT(TestConstants.STPT));
			assertNotNull(itex.getMessage());
		}
	}
}
