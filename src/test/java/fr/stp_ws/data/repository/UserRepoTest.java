package fr.stp_ws.data.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import fr.stp_ws.config.Hibernate;
import fr.stp_ws.config.HibernateUtils;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.AlreadyExistUserException;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.InvalidTokenException;
import fr.stp_ws.domain.exception.NotExistUserException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.UserPreset;
import jakarta.persistence.PersistenceException;

/**
 * User repository tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class UserRepoTest {

	private static Hibernate hibernate;
	private static UserRepo userRepo;
	private User testUser;

	/**
	 * Constructor
	 */
	public UserRepoTest() {
		super();
		// Initialize test fixture
		testUser = TestFixtures.getUser(UserPreset.BCRYPT);
	}

	/**
	 * Set up class fixtures
	 *
	 * @throws TechnicalException
	 */
	@BeforeAll
	static void setUpClass() throws TechnicalException {
		// Initialize Hibernate
		HibernateUtils.initialize();
		hibernate = HibernateUtils.getHibernate();
		// Initialize user repository
		userRepo = new UserRepo(hibernate, HibernateUtils.getSettings());
	}

	/**
	 * Tear down class fixtures
	 *
	 */
	@AfterAll
	static void tearDownClass() {
		// Shut down Hibernate
		HibernateUtils.shutdown();
	}

	/**
	 * Set up test fixtures
	 *
	 * @throws TechnicalException
	 */
	@BeforeEach
	void setUp() throws TechnicalException {
		// Persist test entity
		var session = hibernate.openSession();
		try {
			// Add user
			session.persist(testUser);
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during test data persistence", pex);
		}
	}

	/**
	 * Tear down test fixtures
	 *
	 * @throws TechnicalException
	 */
	@AfterEach
	void tearDown() throws TechnicalException {
		// Remove test entities
		var session = hibernate.openSession();
		try {
			// Delete users
			session.createMutationQuery("DELETE FROM User").executeUpdate();
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during test data cleanup", pex);
		}
	}

	/**
	 * Get user by id tests
	 */
	@Nested
	@DisplayName("Get user by id tests")
	class GetByIdTests {

		/**
		 * Should return an existing user
		 */
		@Test
		@DisplayName("Should return an existing user")
		void shouldReturnExistingUser() throws FunctionalException, TechnicalException {
			// When
			User user = userRepo.getById(testUser.getId());
			// Then
			assertNotNull(user);
			assertEquals(testUser.getId(), user.getId());
			assertEquals(testUser.getName(), user.getName());
			assertEquals(testUser.getEmail(), user.getEmail());
		}

		/**
		 * Should throw exception when user does not exist
		 */
		@Test
		@DisplayName("Should throw exception when user does not exist")
		void shouldThrowExceptionWhenUserDoesNotExist() {
			// When & Then
			NotExistUserException uuex = assertThrows(NotExistUserException.class,
					() -> userRepo.getById(TestConstants.NON_EXISTENT_ID));
			assertNotNull(uuex.getMessage());
		}
	}

	/**
	 * Get user by credentials tests
	 */
	@Nested
	@DisplayName("Get user by credentials tests")
	class GetByCredentialsTests {

		/**
		 * Should return a user with email / password
		 */
		@Test
		@DisplayName("Should return a user with email / password")
		void shouldReturnUserWithEmailPassword() throws FunctionalException, TechnicalException {
			// When
			User user = userRepo.getByCredentials(testUser.getEmail(), TestConstants.REPOSITORY_PASSWORD, null);
			// Then
			assertNotNull(user);
			assertEquals(testUser.getId(), user.getId());
			assertEquals(testUser.getEmail(), user.getEmail());
			assertNotNull(user.getRefreshToken());
			assertNotNull(user.getRefreshTokenExpiry());
		}

		/**
		 * Should throw exception with wrong credentials
		 */
		@Test
		@DisplayName("Should throw exception with wrong credentials")
		void shouldThrowExceptionWithWrongCredentials() {
			// When & Then
			NotExistUserException uuex = assertThrows(NotExistUserException.class,
					() -> userRepo.getByCredentials("wrong@email.com", "wrong_password", null));
			assertNotNull(uuex.getMessage());
		}
	}

	/**
	 * Get user by email and password tests
	 */
	@Nested
	@DisplayName("Get user by email and password tests")
	class GetByEmailAndPasswordTests {

		/**
		 * Should return a user with valid email / password
		 */
		@Test
		@DisplayName("Should return a user with valid email / password")
		void shouldReturnUserWithValidEmailPassword() throws FunctionalException, TechnicalException {
			// When
			User user = userRepo.getByEmailAndPassword(testUser.getEmail(), TestConstants.REPOSITORY_PASSWORD);
			// Then
			assertNotNull(user);
			assertEquals(testUser.getId(), user.getId());
			assertEquals(testUser.getEmail(), user.getEmail());
			assertNotNull(user.getRefreshToken());
			assertNotNull(user.getRefreshTokenExpiry());
		}

		/**
		 * Should throw exception with invalid email / password
		 */
		@Test
		@DisplayName("Should throw exception with invalid email / password")
		void shouldThrowExceptionWithInvalidEmailPassword() {
			// When & Then
			NotExistUserException uuex = assertThrows(NotExistUserException.class,
					() -> userRepo.getByEmailAndPassword("wrong@email.com", "wrong_password"));
			assertNotNull(uuex.getMessage());
		}
	}

	/**
	 * Get user by refresh token tests
	 */
	@Nested
	@DisplayName("Get user by refresh token tests")
	class GetByRefreshTokenTests {

		/**
		 * Should return a user with valid refresh token
		 */
		@Test
		@DisplayName("Should return a user with valid refresh token")
		void shouldReturnUserWithValidRefreshToken() throws FunctionalException, TechnicalException {
			// When
			User user = userRepo.getByRefreshToken(testUser.getRefreshToken());
			// Then
			assertNotNull(user);
			assertEquals(testUser.getId(), user.getId());
			assertNotNull(user.getRefreshToken());
			assertNotNull(user.getRefreshTokenExpiry());
		}

		/**
		 * Should throw exception with invalid refresh token
		 */
		@Test
		@DisplayName("Should throw exception with invalid refresh token")
		void shouldThrowExceptionWithInvalidRefreshToken() {
			// When & Then
			NotExistUserException uuex = assertThrows(NotExistUserException.class,
					() -> userRepo.getByRefreshToken("invalid_refresh_token"));
			assertNotNull(uuex.getMessage());
		}

		/**
		 * Should throw exception with expired refresh token
		 *
		 * @throws TechnicalException
		 */
		@Test
		@DisplayName("Should throw exception with expired refresh token")
		void shouldThrowExceptionWithExpiredRefreshToken() throws TechnicalException {
			// Given
			testUser.setRefreshTokenExpiry(new Timestamp(System.currentTimeMillis() - 1000));
			var session = hibernate.openSession();
			session.merge(testUser);
			hibernate.commit(session);
			// When & Then
			InvalidTokenException itex = assertThrows(InvalidTokenException.class,
					() -> userRepo.getByRefreshToken(testUser.getRefreshToken()));
			assertNotNull(itex.getMessage());
		}
	}

	/**
	 * Add user tests
	 */
	@Nested
	@DisplayName("Add user tests")
	class AddTests {

		/**
		 * Should add a new user
		 */
		@Test
		@DisplayName("Should add a new user")
		void shouldAddNewUser() throws FunctionalException, TechnicalException {
			// Given
			String name = TestConstants.OTHER_NAME;
			String email = TestConstants.OTHER_EMAIL;
			String secret = TestConstants.SECRET;
			// When
			User newUser = userRepo.add(name, email, secret);
			// Then
			assertNotNull(newUser);
			assertEquals(name, newUser.getName());
			assertEquals(email, newUser.getEmail());
			assertTrue(BCrypt.checkpw(secret, newUser.getSecret()));
			assertNotNull(newUser.getRefreshToken());
			assertNotNull(newUser.getRefreshTokenExpiry());
		}

		/**
		 * Should throw exception for existing email / password
		 */
		@Test
		@DisplayName("Should throw exception for existing email / password")
		void shouldThrowExceptionForExistingEmailPassword() {
			// When & Then
			AlreadyExistUserException aeex = assertThrows(AlreadyExistUserException.class,
					() -> userRepo.add("Test User", testUser.getEmail(), TestConstants.REPOSITORY_PASSWORD));
			assertNotNull(aeex.getMessage());
		}
	}

	/**
	 * Update user tests
	 */
	@Nested
	@DisplayName("Update user tests")
	class UpdateTests {

		/**
		 * Should update an existing user
		 */
		@Test
		@DisplayName("Should update an existing user")
		void shouldUpdateExistingUser() throws FunctionalException, TechnicalException {
			// When
			User updatedUser = userRepo.update(testUser.getRefreshToken());
			// Then
			assertNotNull(updatedUser);
			assertEquals(testUser.getId(), updatedUser.getId());
			assertNull(updatedUser.getRefreshToken());
			assertNull(updatedUser.getRefreshTokenExpiry());
		}

		/**
		 * Should throw exception when refresh token is invalid
		 */
		@Test
		@DisplayName("Should throw exception when refresh token is invalid")
		void shouldThrowExceptionWhenRefreshTokenIsInvalid() {
			// When & Then
			NotExistUserException neuex = assertThrows(NotExistUserException.class,
					() -> userRepo.update("invalid_refresh_token"));
			assertNotNull(neuex.getMessage());
		}
	}
}
