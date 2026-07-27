package fr.stp_ws.application.mapper;

import static fr.stp_ws.fixtures.TestConstants.JWT;
import static fr.stp_ws.fixtures.TestConstants.REFRESH_TOKEN;
import static fr.stp_ws.fixtures.TestConstants.STPT;
import static fr.stp_ws.fixtures.TestConstants.EMAIL;
import static fr.stp_ws.fixtures.TestConstants.NAME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.auth.response.UserDTO;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * User mapper tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class UserMapperTest {

	@InjectMocks
	private UserMapper userMapper;

	private User testUser;
	private User testTourist;

	/**
	 * Constructor
	 */
	public UserMapperTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testTourist = TestFixtures.getUser(UserPreset.TOURIST);
	}

	/**
	 * Map user entity to DTO tests
	 */
	@Nested
	@DisplayName("Map user entity to DTO tests")
	class ToDTOTests {

		/**
		 * Should map a valid user to DTO
		 */
		@Test
		@DisplayName("Should map a valid user to DTO")
		void shouldMapValidUserToDTO() {
			// When
			UserDTO userDTO = userMapper.toDTO(testUser, REFRESH_TOKEN, STPT, JWT);
			// Then
			assertNotNull(userDTO);
			assertEquals(NAME, userDTO.getName());
			assertEquals(EMAIL, userDTO.getEmail());
			assertEquals(false, userDTO.getTourist());
			assertEquals(REFRESH_TOKEN, userDTO.getRefreshToken());
			assertEquals(STPT, userDTO.getStpt());
			assertEquals(JWT, userDTO.getJwt());
		}

		/**
		 * Should map a valid tourist office to DTO
		 */
		@Test
		@DisplayName("Should map a valid tourist office to DTO")
		void shouldMapValidTouristOfficeToDTO() {
			// When
			UserDTO userDTO = userMapper.toDTO(testTourist, REFRESH_TOKEN, STPT, JWT);
			// Then
			assertNotNull(userDTO);
			assertEquals(NAME, userDTO.getName());
			assertEquals(EMAIL, userDTO.getEmail());
			assertEquals(true, userDTO.getTourist());
			assertEquals(REFRESH_TOKEN, userDTO.getRefreshToken());
			assertEquals(STPT, userDTO.getStpt());
			assertEquals(JWT, userDTO.getJwt());
		}

		/**
		 * Should map a valid user without tokens to DTO
		 */
		@Test
		@DisplayName("Should map a valid user without tokens to DTO")
		void shouldMapValidUserWithoutTokensToDTO() {
			// When
			UserDTO userDTO = userMapper.toDTO(testUser, null, null, null);
			// Then
			assertNotNull(userDTO);
			assertEquals(NAME, userDTO.getName());
			assertEquals(EMAIL, userDTO.getEmail());
			assertEquals(false, userDTO.getTourist());
			assertNull(userDTO.getRefreshToken());
			assertNull(userDTO.getStpt());
			assertNull(userDTO.getJwt());
		}

		/**
		 * Should return null for a null user
		 */
		@Test
		@DisplayName("Should return null for a null user")
		void shouldReturnNullForNullUser() {
			// When
			UserDTO userDTO = userMapper.toDTO(null, REFRESH_TOKEN, STPT, JWT);
			// Then
			assertNull(userDTO);
		}
	}
}
